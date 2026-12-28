package dev.interviewcoach.app.ui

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

@Composable
fun PreparationScreen(
    domain: PreparationDomain,
    role: String,
    completed: Set<PreparationStage>,
    onDomain: (PreparationDomain) -> Unit,
    onRole: (String) -> Unit,
    onComplete: (PreparationStage) -> Unit,
    onPractice: () -> Unit,
    onBack: () -> Unit
) {
    var stage by remember(domain.name, role) { mutableStateOf(PreparationStage.BASIC) }
    var reveal by remember(domain.name, role, stage) { mutableStateOf(false) }
    val lesson = domain.lessons.getValue(stage)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        TextButton(onClick = onBack) { Text("← Home") }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(
            Brush.linearGradient(listOf(Forest, Color(0xFF1769E0)))).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Eyebrow("Preparation roadmap", Mint)
            Text("Build your interview skills", color = Color.White, fontSize = 27.sp,
                lineHeight = 33.sp, fontWeight = FontWeight.Bold)
            Text("${completed.size} of 3 stages completed", color = Color(0xFFE7F0FC))
            LinearProgressIndicator(progress = { completed.size / 3f },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(8.dp)),
                color = Mint, trackColor = Color.White.copy(alpha = .22f))
        }
        CoachCard {
            CareerPicker(domain, role) { selected, selectedRole ->
                onDomain(selected)
                onRole(selectedRole)
            }
            Text("Focus on ${CareerCatalog.focus(domain.name, role)}.", color = Muted, fontSize = 14.sp)
        }
        Eyebrow("Study stages")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PreparationStage.entries.forEach { item ->
                FilterChip(selected = stage == item, onClick = { stage = item },
                    label = { Text((if (item in completed) "✓ " else "") + item.title, fontSize = 13.sp) },
                    modifier = Modifier.weight(1f))
            }
        }
        CoachCard {
            Eyebrow("Personal study priorities")
            Text("Next for $role", color = Ink, fontWeight = FontWeight.Bold)
            val next = PreparationStage.entries.filter { it !in completed }
            Text(if (next.isEmpty()) "All stages complete. Try a mock interview."
                else next.joinToString(" → ") { it.title }, color = Muted)
        }
        CoachCard {
            Eyebrow(stage.description)
            Text(lesson.topic, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(lesson.question, color = Ink, fontSize = 17.sp, lineHeight = 24.sp)
            TextButton(onClick = { reveal = !reveal }) {
                Text(if (reveal) "Hide explanation" else "Show explanation")
            }
            if (reveal) {
                Text(lesson.explanation, color = Muted, lineHeight = 22.sp)
                lesson.steps.forEachIndexed { index, step ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("${index + 1}.", color = Teal, fontWeight = FontWeight.Bold)
                        Text(step, color = Ink, modifier = Modifier.weight(1f))
                    }
                }
            }
            Text("How to answer", color = Teal, fontWeight = FontWeight.Bold)
            Text(when (stage) {
                PreparationStage.BASIC -> "Define the idea, give a simple example and connect it to the role."
                PreparationStage.ADVANCED -> "Explain your reasoning, compare trade-offs and describe how you would measure the result."
                PreparationStage.PRACTICAL -> "Clarify the goal, explain your steps and finish with a way to check the outcome."
            }, color = Muted, lineHeight = 21.sp)
            if (stage == PreparationStage.BASIC) {
                Text("Role practice", color = Teal, fontWeight = FontWeight.Bold)
                Text("As a $role, how would you apply ${CareerCatalog.focus(domain.name, role)}?",
                    color = Ink, lineHeight = 22.sp)
                Text("Use an example from work, study or a project. Explain your action and the result.",
                    color = Muted, fontSize = 14.sp)
            }
            CoachButton(if (stage in completed) "Completed" else "Mark as studied", { onComplete(stage) },
                enabled = stage !in completed)
        }
        Eyebrow("More ${stage.title} questions")
        CareerCatalog.extraPrompts(domain, role, stage).forEach { (question, guide) ->
            var showGuide by remember(domain.name, role, stage, question) { mutableStateOf(false) }
            CoachCard {
                Text(question, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = { showGuide = !showGuide }) {
                    Text(if (showGuide) "Hide answer guide" else "Show answer guide")
                }
                if (showGuide) Text(guide, color = Muted, lineHeight = 21.sp)
            }
        }
        AiStudyGuide(domain.name, role)
        CoachButton("Try a mock interview", onPractice)
        Text("Questions are practice predictions. Actual interviews may differ.",
            color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
    }
}

@Composable
internal fun SelectionMenu(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(label, color = Muted, fontSize = 13.sp)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)) {
                Text(selected, modifier = Modifier.weight(1f), color = Ink)
                Text("▾", color = Teal)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); expanded = false })
                }
            }
        }
    }
}

