package dev.interviewcoach.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.interviewcoach.app.core.AnswerCoach
import dev.interviewcoach.app.core.AnswerReview
import dev.interviewcoach.app.core.OfflineQuestions
import dev.interviewcoach.app.core.PracticeQuestion
import dev.interviewcoach.app.core.PreparationDomain

data class EvaluatedPracticeAnswer(
    val question: PracticeQuestion,
    val answer: String,
    val review: AnswerReview
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeSetup(
    domain: PreparationDomain,
    role: String,
    level: String,
    type: String,
    onDomainRole: (PreparationDomain, String) -> Unit,
    onLevel: (String) -> Unit,
    onType: (String) -> Unit,
    onStart: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        PageTitle("Set up practice", "Choose any job role for unlimited, tailored questions.")
        CoachCard {
            CareerPicker(domain, role) { selectedDomain, selectedRole ->
                onDomainRole(selectedDomain, selectedRole)
            }
            HorizontalDivider(color = Line)
            Text("Popular roles", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OfflineQuestions.roles.forEach { popular ->
                    FilterChip(
                        selected = popular.equals(role, ignoreCase = true),
                        onClick = { onDomainRole(OfflineQuestions.findDomainForRole(popular), popular) },
                        label = { Text(popular) }
                    )
                }
            }
        }
        ChoiceGroup("Level", OfflineQuestions.levels, level, onLevel)
        ChoiceGroup("Question type", OfflineQuestions.types, type, onType)
        Text(
            "Questions are unlimited and vary each round. Tap Finish & evaluate anytime to see your HR score.",
            color = Muted,
            fontSize = 13.sp
        )
        CoachButton("Start session", onStart)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceGroup(title: String, values: List<String>, selected: String, onSelect: (String) -> Unit) {
    CoachCard {
        Text(title, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            values.forEach { value ->
                FilterChip(selected = value == selected, onClick = { onSelect(value) }, label = { Text(value) })
            }
        }
    }
}

@Composable
fun PracticeSession(
    question: PracticeQuestion,
    index: Int,
    answeredCount: Int,
    answer: String,
    review: AnswerReview?,
    onAnswer: (String) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit
) {
    val canFinish = answeredCount > 0 || answer.isNotBlank()
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PageTitle("Practice session", "${question.role} · ${question.level}")
        Eyebrow("Question ${index + 1} · $answeredCount answered · Unlimited")
        CoachCard {
            Eyebrow(question.type)
            Text(
                question.text,
                color = Ink,
                fontSize = 23.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Bold
            )
            if (question.tip.isNotBlank()) Text("Tip: ${question.tip}", color = Muted, fontSize = 14.sp)
        }
        if (review == null) {
            OutlinedTextField(
                value = answer,
                onValueChange = onAnswer,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Your answer") },
                placeholder = { Text("Write your answer here") },
                minLines = 5,
                maxLines = 12
            )
            CoachButton("Get feedback", onSubmit, answer.isNotBlank())
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onNext,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Skip / Next") }
                OutlinedButton(
                    onClick = onFinish,
                    enabled = canFinish,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Finish & evaluate") }
            }
        } else {
            CoachCard {
                Eyebrow("HR feedback")
                Text("${review.score} / 100", color = Teal, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text(
                    AnswerCoach.hrFeedback(review.score, review.checks),
                    color = Ink,
                    fontSize = 15.sp,
                    lineHeight = 21.sp
                )
                HorizontalDivider(color = Line)
                review.checks.forEach { check ->
                    Text(
                        "${if (check.met) "✓" else "○"}  ${check.label}",
                        color = Ink,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (!check.met) Text(check.advice, color = Muted, fontSize = 14.sp)
                }
            }
            CoachButton("Next question", onNext)
            OutlinedButton(
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    "Finish & evaluate ($answeredCount answered)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun PracticeSummaryScreen(
    role: String,
    level: String,
    evaluated: List<EvaluatedPracticeAnswer>,
    onPracticeMore: () -> Unit,
    onHistory: () -> Unit,
    onHome: () -> Unit
) {
    val average = if (evaluated.isEmpty()) 0 else evaluated.map { it.review.score }.average().toInt()
    val verdict = when {
        evaluated.isEmpty() -> "No answers recorded yet."
        average >= 90 -> "Outstanding! You answered like a confident, prepared candidate."
        average >= 75 -> "Great job! Your answers are relevant, clear, and well structured."
        average >= 55 -> "Good effort! You're on the right track — keep practicing to boost your score."
        else -> "Nice start! Try adding a bit more detail and examples to each answer."
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PageTitle("Session evaluation", "$role · $level")
        CoachCard {
            Eyebrow("Overall HR score")
            Text("$average / 100", color = Teal, fontSize = 38.sp, fontWeight = FontWeight.Bold)
            Text(
                "Evaluated across ${evaluated.size} answered ${if (evaluated.size == 1) "question" else "questions"}",
                color = Ink,
                fontWeight = FontWeight.SemiBold
            )
            LinearProgressIndicator(
                progress = { (average / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
                color = Teal,
                trackColor = Line
            )
            Text(verdict, color = Muted, fontSize = 15.sp, lineHeight = 21.sp)
        }
        if (evaluated.isNotEmpty()) {
            CoachCard {
                Eyebrow("Breakdown")
                val grouped = evaluated.flatMap { it.review.checks }.groupBy { it.label }
                grouped.forEach { (label, checks) ->
                    val met = checks.count { it.met }
                    Text("$label: $met / ${evaluated.size}", color = Ink, fontWeight = FontWeight.SemiBold)
                }
            }
            Eyebrow("Question-by-question review")
            evaluated.forEachIndexed { i, item ->
                CoachCard {
                    Eyebrow("Question ${i + 1} · ${item.review.score}/100")
                    Text(item.question.text, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(item.answer, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
                    Text(
                        AnswerCoach.hrFeedback(item.review.score, item.review.checks),
                        color = Teal,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }
        CoachButton("Practice more", onPracticeMore)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onHistory, modifier = Modifier.weight(1f)) { Text("View history") }
            OutlinedButton(onClick = onHome, modifier = Modifier.weight(1f)) { Text("Home") }
        }
    }
}
