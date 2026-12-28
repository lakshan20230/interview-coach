package dev.interviewcoach.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.interviewcoach.app.core.JdQuestion
import dev.interviewcoach.app.data.CoachAi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun AiStudyGuide(domain: String, role: String) {
    var consent by remember(domain, role) { mutableStateOf(false) }
    var busy by remember(domain, role) { mutableStateOf(false) }
    var questions by remember(domain, role) { mutableStateOf(emptyList<JdQuestion>()) }
    var error by remember(domain, role) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    if (consent) AlertDialog(onDismissRequest = { consent = false },
        title = { Text("Generate an AI study guide?") },
        text = { Text("The selected domain and role will be sent to Gemini through Firebase.") },
        confirmButton = { TextButton(onClick = {
            consent = false
            busy = true
            error = null
            scope.launch {
                try {
                    questions = CoachAi().questions("Job domain: $domain\nRole: $role\nCreate preparation material for this role.")
                } catch (_: kotlinx.coroutines.TimeoutCancellationException) {
                    error = "The AI request timed out."
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    error = "AI is unavailable. The offline lessons remain available."
                } finally { busy = false }
            }
        }) { Text("Send to AI") } },
        dismissButton = { TextButton(onClick = { consent = false }) { Text("Cancel") } })
    CoachCard {
        Eyebrow("AI study guide")
        Text("More practice for this role", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text("Generate extra questions and answer guides for the selected role.", color = Muted)
        OutlinedButton(onClick = { consent = true }, enabled = !busy) { Text("Generate with Gemini") }
        if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        questions.forEach { item ->
            var expanded by remember(item) { mutableStateOf(false) }
            Text(item.category, color = Teal, fontWeight = FontWeight.Bold)
            Text(item.question, color = Ink)
            TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Hide guide" else "Show guide") }
            if (expanded) Text(item.answerGuide, color = Muted)
        }
    }
}
