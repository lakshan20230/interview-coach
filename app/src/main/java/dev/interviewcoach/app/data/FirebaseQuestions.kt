package dev.interviewcoach.app.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import dev.interviewcoach.app.core.PracticeQuestion
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/** Optional read-only question library. Answers and history stay on the device. */
class FirebaseQuestions(private val context: Context) {
    val configured: Boolean get() = FirebaseApp.getApps(context).isNotEmpty()

    suspend fun load(role: String, level: String, type: String): List<PracticeQuestion> {
        if (!configured) return emptyList()
        return try {
            withTimeoutOrNull(5000L) {
                suspendCancellableCoroutine<List<PracticeQuestion>> { continuation ->
                    FirebaseFirestore.getInstance().collection("practice_questions").limit(200).get()
                        .addOnSuccessListener { snapshot ->
                            val items = snapshot.documents.mapNotNull { doc ->
                                fun field(name: String) = (doc.get(name) as? String)?.trim().orEmpty()
                                if (!field("role").equals(role, true) || !field("level").equals(level, true) ||
                                    !field("type").equals(type, true) || field("text").isBlank()) null
                                else PracticeQuestion(doc.id, role, level, type, field("text"), field("tip"))
                            }
                            if (continuation.isActive) continuation.resume(items)
                        }
                        .addOnFailureListener {
                            if (continuation.isActive) continuation.resume(emptyList())
                        }
                }
            }.orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
    }
}
