package dev.interviewcoach.app.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun VoiceControls(question: String, autoRead: Boolean = false, autoSubmit: Boolean = false,
    handsFree: Boolean = false, onTranscript: (String) -> Unit) {
    val context = LocalContext.current
    var engine by remember { mutableStateOf<TextToSpeech?>(null) }
    var ready by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    DisposableEffect(context) {
        val tts = TextToSpeech(context.applicationContext) { status -> ready = status == TextToSpeech.SUCCESS }
        engine = tts
        onDispose { tts.stop(); tts.shutdown() }
    }
    val speech = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val words = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!words.isNullOrBlank()) onTranscript(words)
        }
    }
    fun listen() {
        try {
            engine?.stop()
            speech.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your answer")
            })
        } catch (_: ActivityNotFoundException) {
            message = "Speech input is unavailable on this device. You can type your answer."
        }
    }
    DisposableEffect(ready, question, autoRead, handsFree) {
        val tts = engine
        var active = true
        if (ready && autoRead && tts != null && tts.setLanguage(Locale.getDefault()) >= TextToSpeech.LANG_AVAILABLE) {
            if (handsFree) {
                val handler = Handler(Looper.getMainLooper())
                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit
                    @Deprecated("Deprecated in Android")
                    override fun onError(utteranceId: String?) = Unit
                    override fun onDone(utteranceId: String?) {
                        handler.post { if (active && utteranceId == "question") listen() }
                    }
                })
            }
            tts.speak(question, TextToSpeech.QUEUE_FLUSH, null, "question")
        }
        onDispose { active = false; tts?.stop() }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { listen() }, modifier = Modifier.weight(1f)) { Text("Speak answer") }
            OutlinedButton(onClick = {
                val tts = engine
                if (ready && tts != null) {
                    val language = tts.setLanguage(Locale.getDefault())
                    if (language < TextToSpeech.LANG_AVAILABLE) {
                        message = "Read aloud is unavailable for this language."
                    } else {
                        tts.speak(question, TextToSpeech.QUEUE_FLUSH, null, "question")
                    }
                } else message = "Read aloud is unavailable on this device."
            }, modifier = Modifier.weight(1f)) { Text("Read question") }
        }
        Text(if (autoSubmit) "Your device transcribes speech and submits it to the interviewer automatically."
            else "Speech is handled by your device provider and may use the internet. Review the transcript before continuing.",
            color = Muted, fontSize = 13.sp)
        message?.let { Text(it, color = Muted, fontSize = 13.sp) }
    }
}
