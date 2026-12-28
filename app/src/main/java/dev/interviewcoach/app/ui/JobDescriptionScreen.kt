package dev.interviewcoach.app.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.interviewcoach.app.core.*
import dev.interviewcoach.app.data.JdDocumentReader
import dev.interviewcoach.app.data.CoachAi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun JobDescriptionScreen(onBack: () -> Unit, onMock: (JdAnalysis) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("Pasted description") }
    var analysis by remember { mutableStateOf<JdAnalysis?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var aiConsent by remember { mutableStateOf(false) }
    var aiBusy by remember { mutableStateOf(false) }
    var aiUsed by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            loading = true
            error = null
            scope.launch {
                try {
                    val document = withContext(Dispatchers.IO) { JdDocumentReader(context).read(uri) }
                    text = document.text
                    source = document.name
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    error = e.message?.take(160) ?: "Could not read this document."
                } finally {
                    loading = false
                }
            }
        }
    }
    val result = analysis
    if (aiConsent && result != null) AlertDialog(
        onDismissRequest = { aiConsent = false },
        title = { Text("Use cloud AI?") },
        text = { Text("The first 12,000 characters of this description will be sent to Gemini through Firebase.") },
        confirmButton = { TextButton(onClick = {
            aiConsent = false
            aiBusy = true
            error = null
            scope.launch {
                try {
                    analysis = result.copy(questions = CoachAi().questions(text))
                    aiUsed = true
                } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                    error = "AI request timed out. Your local plan is still available."
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    error = "AI is unavailable. Your local plan is still available."
                } finally { aiBusy = false }
            }
        }) { Text("Send to AI") } },
        dismissButton = { TextButton(onClick = { aiConsent = false }) { Text("Cancel") } }
    )
    BackHandler(enabled = result != null) { if (!aiBusy) { analysis = null; aiUsed = false; error = null } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(enabled = !aiBusy, onClick = { if (result != null) { analysis = null; aiUsed = false; error = null } else onBack() }) {
            Text(if (result == null) "← Home" else "← Edit description")
        }
        if (result == null) {
            PageTitle("Job description studio", "Turn a job description into a study plan.")
            CoachCard {
                Eyebrow("Upload a document")
                Text("PDF, DOCX or TXT", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Up to 8 MB. PDF extraction reads the first 40 pages. Scanned pages need pasted text.",
                    color = Muted, fontSize = 14.sp)
                OutlinedButton(onClick = {
                    picker.launch(arrayOf("application/pdf", "text/plain",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                }, enabled = !loading) { Text("Choose file") }
            }
            if (loading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = text, onValueChange = {
                if (it.length <= 60000) { text = it; source = "Edited description" }
            }, modifier = Modifier.fillMaxWidth(), label = { Text("Paste or edit job description") },
                minLines = 7, maxLines = 16)
            Text("Source · $source", color = Muted, fontSize = 13.sp)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            CoachButton("Analyze description", {
                analysis = JobDescriptionCoach.analyze(text, source)
            }, enabled = text.isNotBlank() && !loading)
            Text("Analysis runs on this device using keyword matching.", color = Muted, fontSize = 14.sp)
        } else {
            PageTitle("Preparation plan", result.title)
            CoachCard {
                Eyebrow("Suggested domain")
                Text(result.domain.name, color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Detected skills", color = Teal, fontWeight = FontWeight.SemiBold)
                Text(result.skills.joinToString(" · ").ifBlank { "No listed skills detected." }, color = Muted)
                Text("Study topic", color = Teal, fontWeight = FontWeight.SemiBold)
                Text(result.domain.lessons.getValue(PreparationStage.ADVANCED).topic, color = Muted)
            }
            JdItems("Qualifications", result.qualifications)
            JdItems("Experience", result.experience)
            JdItems("Responsibilities", result.responsibilities)
            Eyebrow(if (aiUsed) "AI-generated practice" else "Personalized practice")
            if (aiBusy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            OutlinedButton(onClick = { aiConsent = true }, enabled = !aiBusy) {
                Text("Generate questions with AI")
            }
            result.questions.forEach { item ->
                var expanded by remember(item) { mutableStateOf(false) }
                CoachCard {
                    Eyebrow(item.category)
                    Text(item.question, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = { expanded = !expanded }) {
                        Text(if (expanded) "Hide guide" else "Show answer guide")
                    }
                    if (expanded) Text(item.answerGuide, color = Muted)
                }
            }
            Text("These are preparation predictions. Actual interview questions may differ.",
                color = Muted, fontSize = 14.sp)
            CoachButton("Start JD mock interview", { onMock(result) }, enabled = !aiBusy)
        }
    }
}

@Composable
private fun JdItems(title: String, items: List<String>) {
    CoachCard {
        Eyebrow(title)
        if (items.isEmpty()) Text("No matching lines detected.", color = Muted)
        items.forEach { Text("• $it", color = Ink, lineHeight = 21.sp) }
    }
}
