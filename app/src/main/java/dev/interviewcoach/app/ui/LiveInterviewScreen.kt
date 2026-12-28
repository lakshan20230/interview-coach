package dev.interviewcoach.app.ui

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.interviewcoach.app.core.InterviewTurnFeedback
import dev.interviewcoach.app.core.LiveInterviewFlow
import dev.interviewcoach.app.core.MockAnswer
import dev.interviewcoach.app.core.PreparationDomain
import dev.interviewcoach.app.data.CoachAi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LiveInterviewSetup(
    domain: PreparationDomain, role: String, onDomain: (PreparationDomain) -> Unit,
    onRole: (String) -> Unit, onStart: (Boolean) -> Unit, onBack: () -> Unit,
    aiAvailable: Boolean
) {
    var useAi by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        TextButton(onClick = onBack) { Text("← Home") }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(Forest, Color(0xFF1769E0)))).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Eyebrow("Live interview studio", Mint)
            Text("Live AI HR interview", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("A real-time 5-minute conversation. Gemini listens to every answer and asks natural HR follow-up questions tailored to what you say.",
                color = Color(0xFFE7F0FC))
        }
        CoachCard {
            CareerPicker(domain, role) { selected, selectedRole ->
                onDomain(selected)
                onRole(selectedRole)
            }
        }
        CoachCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = useAi && aiAvailable, onCheckedChange = { useAi = it }, enabled = aiAvailable)
                Text("Use Gemini as your live HR interviewer", color = Ink, modifier = Modifier.weight(1f))
            }
            Text("With AI on, your role and interview answers are sent to Gemini in real time for follow-ups and supportive HR feedback. If AI is unavailable, smart local HR follow-ups continue seamlessly.",
                color = Muted, fontSize = 14.sp)
            Text("Speech is handled by your device provider and may use the internet.", color = Muted, fontSize = 14.sp)
            if (!aiAvailable) Text("AI follow-ups are unavailable for this account.", color = Muted)
        }
        CoachButton("Start 5-minute live interview", { onStart(useAi && aiAvailable) })
    }
}

@Composable
fun LiveInterviewSession(
    domain: PreparationDomain, role: String, useAi: Boolean,
    onFinish: (List<MockAnswer>, List<InterviewTurnFeedback>) -> Unit,
    onExit: () -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    var question by remember { mutableStateOf(LiveInterviewFlow.question(0, domain, role)) }
    var askedQuestions by remember { mutableStateOf(setOf(LiveInterviewFlow.question(0, domain, role))) }
    var draft by remember { mutableStateOf("") }
    var answers by remember { mutableStateOf(emptyList<MockAnswer>()) }
    var aiTurns by remember { mutableStateOf(emptyList<InterviewTurnFeedback>()) }
    var aiActive by remember { mutableStateOf(useAi) }
    var autoSubmit by remember { mutableStateOf(useAi) }
    var handsFree by remember { mutableStateOf(useAi) }
    var aiNotice by remember { mutableStateOf<String?>(null) }
    var remaining by remember { mutableLongStateOf(LiveInterviewFlow.DURATION_MS) }
    var busy by remember { mutableStateOf(false) }
    var awaitingRetry by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    var confirmExit by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val deadline = remember { SystemClock.elapsedRealtime() + LiveInterviewFlow.DURATION_MS }
    val finishCallback by rememberUpdatedState(onFinish)

    fun finish() {
        if (done) return
        done = true
        val result = if (draft.isBlank()) answers else answers + MockAnswer(question, draft.trim(), "Live HR")
        finishCallback(result, aiTurns)
    }

    fun advance(next: String?) {
        if (done) return
        awaitingRetry = false
        val previous = answers.lastOrNull()?.answer.orEmpty()
        val nextIndex = index + 1
        val nextText = next?.takeIf { it.isNotBlank() }
            ?: if (nextIndex < LiveInterviewFlow.QUESTION_COUNT) {
                LiveInterviewFlow.question(nextIndex, domain, role, previous)
            } else {
                LiveInterviewFlow.nextHrQuestion(nextIndex, domain, role, previous, askedQuestions)
            }
        index = nextIndex
        question = nextText
        askedQuestions = askedQuestions + nextText
    }

    suspend fun requestNextTurn() {
        busy = true
        awaitingRetry = false
        aiNotice = null
        val isFinalTime = remaining <= 15_000L
        try {
            val turn = CoachAi().interviewTurn(role, answers, finalTurn = isFinalTime)
            if (!done) {
                aiTurns = aiTurns + turn.review.copy(answerIndex = answers.lastIndex)
                if (isFinalTime) finish() else advance(turn.nextQuestion)
            }
        } catch (_: TimeoutCancellationException) {
            if (!done) {
                awaitingRetry = true
                aiNotice = "Gemini took too long to respond. Retry or continue with local HR follow-ups."
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            if (!done) {
                awaitingRetry = true
                aiNotice = "Gemini could not respond right now. Check your connection and Firebase AI setup, then retry."
            }
        } finally { busy = false }
    }

    fun submitAnswer(value: String) {
        if (done || busy || awaitingRetry || value.isBlank()) return
        answers = answers + MockAnswer(question, value.trim().take(5000), "Live HR")
        draft = ""
        if (aiActive) scope.launch { requestNextTurn() } else advance(null)
    }

    LaunchedEffect(deadline) {
        while (!done) {
            remaining = (deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0)
            if (remaining == 0L) {
                finish()
                break
            }
            delay(250)
        }
    }

    BackHandler { confirmExit = true }
    if (confirmExit) AlertDialog(
        onDismissRequest = { confirmExit = false },
        title = { Text("End this live interview?") },
        text = { Text("Finish to view and save your HR report, or discard this session.") },
        confirmButton = { TextButton(onClick = { confirmExit = false; finish() }) { Text("Finish & report") } },
        dismissButton = {
            Row {
                TextButton(onClick = { confirmExit = false; done = true; onExit() }) { Text("Discard") }
                TextButton(onClick = { confirmExit = false }) { Text("Continue") }
            }
        }
    )

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PageTitle(if (aiActive) "Live AI HR interview" else "Live HR interview", role)
        val seconds = (remaining + 999) / 1000
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Time left  %d:%02d".format(seconds / 60, seconds % 60),
                color = if (seconds <= 30) MaterialTheme.colorScheme.error else Teal,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Eyebrow("LIVE · Q${index + 1}")
        }
        LinearProgressIndicator(
            progress = { remaining.toFloat() / LiveInterviewFlow.DURATION_MS },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
            color = if (seconds <= 30) MaterialTheme.colorScheme.error else Teal,
            trackColor = Line
        )

        if (answers.isNotEmpty()) {
            val lastAnswer = answers.last()
            CoachCard {
                Eyebrow("Last exchange")
                Text("You: ${lastAnswer.answer}", color = Muted, fontSize = 14.sp, lineHeight = 19.sp)
                if (aiTurns.isNotEmpty() && aiTurns.last().answerIndex == answers.lastIndex) {
                    HorizontalDivider(color = Line)
                    Text(
                        "HR feedback · ${aiTurns.last().score}/100",
                        color = Teal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(aiTurns.last().feedback, color = Ink, fontSize = 14.sp, lineHeight = 19.sp)
                }
            }
        }

        CoachCard {
            Eyebrow(if (aiActive) "Gemini HR asks" else "HR interviewer asks")
            Text(
                question,
                color = Ink,
                fontSize = 22.sp,
                lineHeight = 29.sp,
                fontWeight = FontWeight.Bold
            )
        }

        aiNotice?.let { Text(it, color = Muted, fontSize = 14.sp) }

        if (busy) {
            CoachCard {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Teal)
                Text(
                    "HR interviewer is listening and preparing your next question...",
                    color = Muted,
                    fontSize = 14.sp
                )
            }
        }

        if (!busy && !awaitingRetry) {
            if (useAi) Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = autoSubmit, onCheckedChange = { autoSubmit = it })
                Text("Submit spoken answers automatically", color = Ink, modifier = Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = handsFree, onCheckedChange = { handsFree = it; if (it) autoSubmit = true })
                Text("Listen automatically after each question", color = Ink, modifier = Modifier.weight(1f))
            }
            VoiceControls(question, autoRead = true, autoSubmit = autoSubmit || handsFree, handsFree = handsFree) { spoken ->
                val transcript = (if (draft.isBlank()) spoken else "$draft $spoken").take(5000)
                if (autoSubmit || handsFree) submitAnswer(transcript) else draft = transcript
            }
        }

        OutlinedTextField(
            draft,
            { if (it.length <= 5000) draft = it },
            modifier = Modifier.fillMaxWidth(),
            enabled = !busy && !awaitingRetry,
            label = { Text("Your answer") },
            placeholder = { Text("Speak or type your answer...") },
            minLines = 4,
            maxLines = 10
        )

        if (awaitingRetry) {
            CoachButton("Retry Gemini", { scope.launch { requestNextTurn() } })
            TextButton(onClick = {
                aiActive = false
                aiNotice = "Continuing with smart local HR questions."
                advance(null)
            }) { Text("Continue with local HR questions") }
        } else {
            CoachButton(
                "Send answer & next question",
                { submitAnswer(draft) },
                enabled = draft.isNotBlank() && !busy
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${answers.size} answered · ends at 5:00",
                color = Muted,
                fontSize = 13.sp
            )
            TextButton(onClick = { confirmExit = true }) { Text("Finish & report") }
        }
    }
}
