package dev.interviewcoach.app.data

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class FirebaseAuthManager(private val context: Context) {
    val configured: Boolean get() = FirebaseApp.getApps(context).isNotEmpty()

    private val auth: FirebaseAuth?
        get() = if (configured) FirebaseAuth.getInstance() else null

    val currentUser: FirebaseUser?
        get() = auth?.currentUser

    val authStateFlow: Flow<FirebaseUser?> = callbackFlow {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val listener = FirebaseAuth.AuthStateListener { authInstance ->
            trySend(authInstance.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose {
            firebaseAuth.removeAuthStateListener(listener)
        }
    }

    suspend fun signUp(
        email: String,
        password: String,
        displayName: String,
        confirmPassword: String = password
    ): Result<FirebaseUser> {
        if (!configured) {
            return Result.failure(IllegalStateException("Firebase is not configured. Please add google-services.json to connect to Firebase."))
        }
        val cleanEmail = email.trim()
        val cleanPassword = password.trim()
        val cleanConfirm = confirmPassword.trim()
        val cleanName = displayName.trim()

        val validationError = validateSignUp(cleanName, cleanEmail, cleanPassword, cleanConfirm)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }

        return try {
            val user = suspendCancellableCoroutine<FirebaseUser> { continuation ->
                auth?.createUserWithEmailAndPassword(cleanEmail, cleanPassword)
                    ?.addOnSuccessListener { authResult ->
                        val createdUser = authResult.user
                        if (createdUser != null) {
                            if (continuation.isActive) continuation.resume(createdUser)
                        } else {
                            if (continuation.isActive) continuation.resumeWith(Result.failure(Exception("User creation failed.")))
                        }
                    }
                    ?.addOnFailureListener { exception ->
                        if (continuation.isActive) continuation.resumeWith(Result.failure(exception))
                    }
            }

            if (cleanName.isNotBlank()) {
                updateDisplayName(user, cleanName)
            }
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendEmailVerification(): Result<Unit> {
        if (!configured) {
            return Result.failure(IllegalStateException("Firebase is not configured. Please add google-services.json to connect to Firebase."))
        }
        val user = currentUser
            ?: return Result.failure(IllegalStateException("No signed-in user found."))

        return try {
            suspendCancellableCoroutine<Unit> { continuation ->
                user.sendEmailVerification()
                    .addOnSuccessListener {
                        if (continuation.isActive) continuation.resume(Unit)
                    }
                    .addOnFailureListener { exception ->
                        if (continuation.isActive) continuation.resumeWith(Result.failure(exception))
                    }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun reloadUser(): Result<FirebaseUser?> {
        if (!configured) {
            return Result.failure(IllegalStateException("Firebase is not configured. Please add google-services.json to connect to Firebase."))
        }
        val user = currentUser ?: return Result.success(null)

        return try {
            suspendCancellableCoroutine<Unit> { continuation ->
                user.reload()
                    .addOnSuccessListener {
                        if (continuation.isActive) continuation.resume(Unit)
                    }
                    .addOnFailureListener { exception ->
                        if (continuation.isActive) continuation.resumeWith(Result.failure(exception))
                    }
            }
            Result.success(auth?.currentUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logIn(email: String, password: String): Result<FirebaseUser> {
        if (!configured) {
            return Result.failure(IllegalStateException("Firebase is not configured. Please add google-services.json to connect to Firebase."))
        }
        val cleanEmail = email.trim()
        val cleanPassword = password.trim()

        if (cleanEmail.isBlank()) return Result.failure(IllegalArgumentException("Email cannot be empty."))
        if (cleanPassword.isBlank()) return Result.failure(IllegalArgumentException("Password cannot be empty."))

        return try {
            val user = suspendCancellableCoroutine<FirebaseUser> { continuation ->
                auth?.signInWithEmailAndPassword(cleanEmail, cleanPassword)
                    ?.addOnSuccessListener { authResult ->
                        val signedInUser = authResult.user
                        if (signedInUser != null) {
                            if (continuation.isActive) continuation.resume(signedInUser)
                        } else {
                            if (continuation.isActive) continuation.resumeWith(Result.failure(Exception("Sign in failed.")))
                        }
                    }
                    ?.addOnFailureListener { exception ->
                        if (continuation.isActive) continuation.resumeWith(Result.failure(exception))
                    }
            }
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        if (!configured) {
            return Result.failure(IllegalStateException("Firebase is not configured. Please add google-services.json to connect to Firebase."))
        }
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank()) return Result.failure(IllegalArgumentException("Email cannot be empty."))

        return try {
            suspendCancellableCoroutine<Unit> { continuation ->
                auth?.sendPasswordResetEmail(cleanEmail)
                    ?.addOnSuccessListener {
                        if (continuation.isActive) continuation.resume(Unit)
                    }
                    ?.addOnFailureListener { exception ->
                        if (continuation.isActive) continuation.resumeWith(Result.failure(exception))
                    }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithGoogle(activityContext: Context, webClientIdOverride: String? = null): Result<FirebaseUser> {
        if (!configured) {
            return Result.failure(IllegalStateException("Firebase is not configured. Please add google-services.json to connect to Firebase."))
        }
        val webClientId = webClientIdOverride.takeIf { !it.isNullOrBlank() }
            ?: getWebClientId()

        if (webClientId.isBlank() || webClientId == "YOUR_WEB_CLIENT_ID") {
            return Result.failure(IllegalStateException("Google Web Client ID is not set. Enable Google Sign-In in Firebase Console and configure default_web_client_id in strings.xml."))
        }

        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(activityContext)
            val result = credentialManager.getCredential(context = activityContext, request = request)

            val credential = result.credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)

                val user = suspendCancellableCoroutine<FirebaseUser> { continuation ->
                    auth?.signInWithCredential(firebaseCredential)
                        ?.addOnSuccessListener { authResult ->
                            val signedInUser = authResult.user
                            if (signedInUser != null) {
                                if (continuation.isActive) continuation.resume(signedInUser)
                            } else {
                                if (continuation.isActive) continuation.resumeWith(Result.failure(Exception("Google Sign-In failed.")))
                            }
                        }
                        ?.addOnFailureListener { exception ->
                            if (continuation.isActive) continuation.resumeWith(Result.failure(exception))
                        }
                }
                Result.success(user)
            } else {
                Result.failure(Exception("Unsupported credential type received from Google Sign-In."))
            }
        } catch (e: GetCredentialCancellationException) {
            Result.failure(Exception("Google Sign-In was cancelled."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getWebClientId(): String {
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId != 0) {
            val clientId = context.getString(resId)
            if (clientId.isNotBlank() && clientId != "YOUR_WEB_CLIENT_ID") {
                return clientId
            }
        }
        return ""
    }

    fun signOut() {
        auth?.signOut()
    }

    private suspend fun updateDisplayName(user: FirebaseUser, name: String) {
        try {
            suspendCancellableCoroutine<Unit> { continuation ->
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build()
                user.updateProfile(profileUpdates)
                    .addOnCompleteListener {
                        if (continuation.isActive) continuation.resume(Unit)
                    }
            }
        } catch (_: Exception) {
            // Non-critical profile name update failure
        }
    }

    companion object {
        fun validateSignUp(
            fullName: String,
            email: String,
            password: String,
            confirmPassword: String
        ): String? = when {
            fullName.isBlank() -> "Full name cannot be empty."
            email.isBlank() -> "Email cannot be empty."
            password.length < 6 -> "Password must be at least 6 characters."
            confirmPassword.isBlank() -> "Please confirm your password."
            password != confirmPassword -> "Passwords do not match."
            else -> null
        }
    }
}

