package dev.interviewcoach.app.ui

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
import dev.interviewcoach.app.core.*
import dev.interviewcoach.app.data.CoachAi
import dev.interviewcoach.app.data.AiInterviewScore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

@Composable
fun MockSetup(
    domain: PreparationDomain, role: String, onDomain: (PreparationDomain) -> Unit,
    onRole: (String) -> Unit, onStart: () -> Unit, onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        TextButton(onClick = onBack) { Text("← Home") }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(Forest, Color(0xFF1769E0)))).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Eyebrow("Interview studio", Mint)
            Text("Mock interview", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Four questions. Type your answers and review your report at the end.", color = Color(0xFFE7F0FC))
        }
        CoachCard {
            CareerPicker(domain, role) { selected, selectedRole ->
                onDomain(selected)
                onRole(selectedRole)
            }
        }
        CoachCard {
            Eyebrow("Session format")
            Text("Role knowledge · Scenario · HR", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Questions use domain study material. Local feedback checks answer structure and detail.",
                color = Muted)
        }
        CoachButton("Start mock interview", onStart)
    }
}

@Composable
fun MockSession(
    question: PracticeQuestion, index: Int, total: Int, answer: String,
    onAnswer: (String) -> Unit, onNext: () -> Unit, onExit: () -> Unit
) {
    var confirmExit by remember { mutableStateOf(false) }
    BackHandler { confirmExit = true }
    if (confirmExit) AlertDialog(onDismissRequest = { confirmExit = false },
        title = { Text("Leave this interview?") },
        text = { Text("This unfinished session will be discarded.") },
        confirmButton = { TextButton(onClick = onExit) { Text("Leave session") } },
        dismissButton = { TextButton(onClick = { confirmExit = false }) { Text("Keep going") } })
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        PageTitle("Mock interview", question.role)
        Eyebrow("Question ${index + 1} of $total")
        LinearProgressIndicator(progress = { (index + 1).toFloat() / total },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
            color = Teal, trackColor = Line)
        CoachCard {
            Eyebrow(question.type)
            Text(question.text, color = Ink, fontSize = 23.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)
        }
        OutlinedTextField(value = answer, onValueChange = { if (it.length <= 5000) onAnswer(it) },
            modifier = Modifier.fillMaxWidth(), label = { Text("Your answer") },
            minLines = 6, maxLines = 14, supportingText = { Text("${answer.length}/5000") })
        CoachButton(if (index + 1 == total) "Finish and view report" else "Next question",
            onNext, answer.isNotBlank())
        Text("Feedback will appear after the final question.", color = Muted, fontSize = 14.sp)
        TextButton(onClick = { confirmExit = true }) { Text("Leave session") }
    }
}

@Composable
fun MockReportScreen(report: MockReport, onBack: () -> Unit, onShare: () -> Unit, onCopy: () -> Unit) {
    var expanded by remember(report.id) { mutableStateOf(false) }
    var consent by remember(report.id) { mutableStateOf(false) }
    var busy by remember(report.id) { mutableStateOf(false) }
    var feedback by remember(report.id) { mutableStateOf<AiInterviewScore?>(null) }
    var error by remember(report.id) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    if (consent) AlertDialog(onDismissRequest = { consent = false },
        title = { Text("Use cloud AI feedback?") },
        text = { Text("Your interview questions and answers will be sent to Gemini through Firebase.") },
        confirmButton = { TextButton(onClick = {
            consent = false
            busy = true
            error = null
            scope.launch {
                try {
                    feedback = CoachAi().interviewScore(report)
                } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                    error = "AI feedback timed out."
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    error = "AI feedback is unavailable. The local report remains available."
                } finally { busy = false }
            }
        }) { Text("Send to AI") } },
        dismissButton = { TextButton(onClick = { consent = false }) { Text("Cancel") } })
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        TextButton(onClick = onBack) { Text("← Back") }
        PageTitle("Interview report", "${report.domain} · ${report.role}")
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(Forest, Color(0xFF1769E0)))).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Eyebrow("Answer structure", Mint)
            Text("${report.average} / 100", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("${report.answers.size} answers reviewed", color = Color(0xFFE7F0FC))
        }
        Text("This local score checks writing structure and detail. It does not assess technical accuracy.",
            color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
        if (report.aiTurns.isNotEmpty()) {
            CoachCard {
                Eyebrow("Live AI feedback")
                Text("${report.aiTurns.map { it.score }.average().toInt()} / 100", color = Teal,
                    fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Average of ${report.aiTurns.size} AI reviewed answers. This is practice feedback.", color = Muted)
                report.aiTurns.forEach { turn ->
                    Text("Answer ${turn.answerIndex + 1} · ${turn.score}/100", color = Ink, fontWeight = FontWeight.SemiBold)
                    Text(turn.feedback, color = Muted)
                }
            }
        }
        OutlinedButton(onClick = { consent = true }, enabled = !busy && report.answers.isNotEmpty()) { Text("Get AI score and feedback") }
        if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        feedback?.let {
            CoachCard {
                Eyebrow("AI feedback")
                Text("Estimated score  ${it.score} / 100", color = Teal, fontWeight = FontWeight.Bold)
                Text(it.feedback, color = Ink, lineHeight = 22.sp)
                Text("AI feedback may be inaccurate and is not saved with this report.", color = Muted, fontSize = 13.sp)
            }
        }
        CoachCard {
            Eyebrow("Feedback breakdown")
            report.checkSummary().forEach { (label, count, advice) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(label, color = Ink, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    Text("$count/${report.answers.size}", color = Teal)
                }
                LinearProgressIndicator(progress = { count.toFloat() / report.answers.size.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth().height(6.dp), color = Teal, trackColor = Line)
                if (count < report.answers.size) Text(advice, color = Muted, fontSize = 14.sp)
            }
        }
        TextButton(onClick = { expanded = !expanded }) {
            Text(if (expanded) "Hide answers" else "Review questions and answers")
        }
        if (expanded) report.answers.forEachIndexed { index, item ->
            CoachCard {
                Eyebrow("Question ${index + 1} · ${item.category}")
                Text(item.question, color = Ink, fontWeight = FontWeight.Bold)
                Text(item.answer, color = Muted, lineHeight = 21.sp)
            }
        }
        CoachButton("Share report", onShare)
        OutlinedButton(onClick = onCopy, modifier = Modifier.fillMaxWidth()) { Text("Copy report") }
    }
}

@Composable
fun ReportHistory(reports: List<MockReport>, onReport: (MockReport) -> Unit) {
    if (reports.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Eyebrow("Mock interview progress")
        CoachCard {
            Text("Recent structure scores", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            reports.take(6).forEach { report ->
                val date = DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(report.createdAt))
                Text("$date · ${report.role} · ${report.average}/100", color = Muted, fontSize = 14.sp)
                LinearProgressIndicator(progress = { report.average / 100f },
                    modifier = Modifier.fillMaxWidth().height(7.dp), color = Teal, trackColor = Line)
                TextButton(onClick = { onReport(report) }) { Text("View report") }
            }
        }
        reports.drop(6).forEach { report ->
            TextButton(onClick = { onReport(report) }) {
                Text("${report.role} · ${DateFormat.getDateInstance().format(Date(report.createdAt))} · View report")
            }
        }
    }
}

