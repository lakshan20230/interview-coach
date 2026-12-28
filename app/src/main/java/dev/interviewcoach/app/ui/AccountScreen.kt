package dev.interviewcoach.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.interviewcoach.app.R
import dev.interviewcoach.app.data.FirebaseAuthManager
import kotlinx.coroutines.launch

@Composable
fun AccountScreen(
    authManager: FirebaseAuthManager,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val observedUser by authManager.authStateFlow.collectAsState(initial = authManager.currentUser)
    var currentUser by remember { mutableStateOf(authManager.currentUser) }
    var isEmailVerified by remember { mutableStateOf(authManager.currentUser?.isEmailVerified == true) }

    LaunchedEffect(observedUser) {
        currentUser = observedUser
        isEmailVerified = observedUser?.isEmailVerified == true
    }

    var isSignUpMode by remember { mutableStateOf(false) }
    var isResetMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Image(painterResource(R.drawable.coach_logo), "Interview Coach logo", Modifier.size(64.dp))

        when {
            currentUser != null && isEmailVerified -> {
                val user = currentUser!!
                PageTitle(
                    "Your Account",
                    "Connected to Firebase Authentication."
                )
                CoachCard {
                    Eyebrow("Signed In User")
                    Text(
                        user.displayName.takeIf { !it.isNullOrBlank() } ?: "Interview Candidate",
                        color = Ink,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Email: ${user.email ?: "N/A"}", color = Muted, fontSize = 15.sp)
                    Text("User ID: ${user.uid}", color = Muted, fontSize = 13.sp)

                    Spacer(Modifier.height(8.dp))
                    CoachButton("Log out", onClick = {
                        authManager.signOut()
                        currentUser = null
                        isEmailVerified = false
                        errorMessage = null
                        successMessage = "Logged out successfully."
                    })
                }
                if (successMessage != null) {
                    Text(successMessage!!, color = Teal, fontSize = 14.sp)
                }

                TextButton(
                    onClick = onContinue,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Continue to practice")
                }
            }

            currentUser != null && !isEmailVerified -> {
                val user = currentUser!!
                PageTitle(
                    "Verify your email",
                    "We sent a verification link to your inbox."
                )
                CoachCard {
                    Eyebrow("Email Verification")
                    Text(
                        user.email ?: "Your email address",
                        color = Ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Open the link in your email to verify your account, then tap below to continue. Check your Spam or Junk folder if you don't see it.",
                        color = Muted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )

                    if (errorMessage != null) {
                        Text(errorMessage!!, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                    }

                    if (successMessage != null) {
                        Text(successMessage!!, color = Teal, fontSize = 14.sp)
                    }

                    if (isLoading) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Teal)
                        }
                    } else {
                        CoachButton("I've verified — Continue", onClick = {
                            coroutineScope.launch {
                                isLoading = true
                                errorMessage = null
                                successMessage = null
                                val result = authManager.reloadUser()
                                result.onSuccess { refreshed ->
                                    currentUser = refreshed
                                    val verified = refreshed?.isEmailVerified == true
                                    isEmailVerified = verified
                                    if (verified) {
                                        onContinue()
                                    } else {
                                        errorMessage = "Email not verified yet. Please click the verification link in your email and try again."
                                    }
                                }.onFailure { e ->
                                    errorMessage = e.localizedMessage ?: "Couldn't refresh verification status."
                                }
                                isLoading = false
                            }
                        })

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = {
                                coroutineScope.launch {
                                    isLoading = true
                                    errorMessage = null
                                    successMessage = null
                                    val result = authManager.sendEmailVerification()
                                    result.onSuccess {
                                        successMessage = "Verification email resent. Check your inbox."
                                    }.onFailure { e ->
                                        errorMessage = e.localizedMessage ?: "Failed to resend verification email."
                                    }
                                    isLoading = false
                                }
                            }) {
                                Text("Resend email")
                            }

                            TextButton(onClick = {
                                authManager.signOut()
                                currentUser = null
                                isEmailVerified = false
                                errorMessage = null
                                successMessage = null
                            }) {
                                Text("Use another email")
                            }
                        }
                    }
                }
            }

            else -> {
                val title = when {
                    isResetMode -> "Reset Password"
                    isSignUpMode -> "Create an account"
                    else -> "Welcome back"
                }
                val subtitle = when {
                    isResetMode -> "Enter your email to receive a password reset link."
                    isSignUpMode -> "Start your Interview Coach journey with Firebase."
                    else -> "Log in with your Firebase credentials."
                }

                PageTitle(title, subtitle)

                CoachCard {
                    if (!authManager.configured) {
                        Text(
                            "Firebase is not configured in this app build. Add google-services.json to connect to live Firebase Auth.",
                            color = Muted,
                            fontSize = 14.sp
                        )
                    }

                    if (!isResetMode) {
                        OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    isLoading = true
                                    errorMessage = null
                                    successMessage = null
                                    val result = authManager.signInWithGoogle(context)
                                    result.onSuccess { user ->
                                        currentUser = user
                                        isEmailVerified = true
                                        onContinue()
                                    }.onFailure { e ->
                                        errorMessage = e.localizedMessage ?: "Google Sign-In failed."
                                    }
                                    isLoading = false
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Line),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "G",
                                    fontWeight = FontWeight.Bold,
                                    color = Teal,
                                    fontSize = 18.sp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Sign in with Google",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f), color = Line)
                            Text(
                                "  OR  ",
                                color = Muted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f), color = Line)
                        }
                    }

                    if (isSignUpMode && !isResetMode) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; errorMessage = null; successMessage = null },
                            label = { Text("Full name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMessage = null; successMessage = null },
                        label = { Text("Email address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!isResetMode) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; errorMessage = null; successMessage = null },
                            label = { Text("Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (isSignUpMode && !isResetMode) {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it; errorMessage = null; successMessage = null },
                            label = { Text("Confirm password") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (errorMessage != null) {
                        Text(errorMessage!!, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                    }

                    if (successMessage != null) {
                        Text(successMessage!!, color = Teal, fontSize = 14.sp)
                    }

                    if (isLoading) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Teal)
                        }
                    } else {
                        val buttonLabel = when {
                            isResetMode -> "Send Reset Link"
                            isSignUpMode -> "Sign up"
                            else -> "Log in"
                        }

                        CoachButton(buttonLabel, onClick = {
                            coroutineScope.launch {
                                isLoading = true
                                errorMessage = null
                                successMessage = null

                                if (isResetMode) {
                                    val result = authManager.sendPasswordReset(email)
                                    result.onSuccess {
                                        successMessage = "Password reset email sent! Check your inbox."
                                    }.onFailure { e ->
                                        errorMessage = e.localizedMessage ?: "Failed to send reset link."
                                    }
                                } else if (isSignUpMode) {
                                    val result = authManager.signUp(email, password, name, confirmPassword)
                                    result.onSuccess { user ->
                                        currentUser = user
                                        isEmailVerified = user.isEmailVerified
                                        password = ""
                                        confirmPassword = ""
                                        val verifyResult = authManager.sendEmailVerification()
                                        verifyResult.onSuccess {
                                            successMessage = "Account created! Verification link sent to ${user.email ?: email.trim()}."
                                        }.onFailure { e ->
                                            errorMessage = "Account created, but couldn't send verification email: ${e.localizedMessage ?: "please tap Resend email."}"
                                        }
                                    }.onFailure { e ->
                                        errorMessage = e.localizedMessage ?: "Sign up failed."
                                    }
                                } else {
                                    val result = authManager.logIn(email, password)
                                    result.onSuccess { user ->
                                        currentUser = user
                                        val verified = user.isEmailVerified
                                        isEmailVerified = verified
                                        password = ""
                                        if (verified) {
                                            onContinue()
                                        } else {
                                            successMessage = "Please verify your email address to continue."
                                        }
                                    }.onFailure { e ->
                                        errorMessage = e.localizedMessage ?: "Login failed."
                                    }
                                }
                                isLoading = false
                            }
                        })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isResetMode) {
                            TextButton(onClick = {
                                isSignUpMode = !isSignUpMode
                                confirmPassword = ""
                                errorMessage = null
                                successMessage = null
                            }) {
                                Text(if (isSignUpMode) "Already have an account? Log in" else "New here? Sign up")
                            }
                        }

                        TextButton(onClick = {
                            isResetMode = !isResetMode
                            confirmPassword = ""
                            errorMessage = null
                            successMessage = null
                        }) {
                            Text(if (isResetMode) "Back to login" else "Forgot password?")
                        }
                    }
                }

                TextButton(
                    onClick = onContinue,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Continue to practice")
                }
            }
        }
    }
}
