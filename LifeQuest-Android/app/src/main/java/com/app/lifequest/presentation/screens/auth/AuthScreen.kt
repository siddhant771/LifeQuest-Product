package com.app.lifequest.presentation.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.app.lifequest.data.local.OfflineProofQueue
import com.app.lifequest.data.di.LocalAppDependencies
import retrofit2.HttpException
import java.io.IOException
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(onAuthenticated: (needsOnboarding: Boolean) -> Unit) {
    var isRegister by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val appDependencies = LocalAppDependencies.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                Text(
                    "LQ",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 17.dp, vertical = 12.dp)
                )
            }
            Text(
                if (isRegister) "Start your next chapter." else "Make progress feel possible.",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Set meaningful goals. Follow a clear plan. Celebrate every step.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        if (isRegister) "Create your account" else "Welcome back",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (isRegister) "A few details and your journey begins."
                        else "Sign in to continue building momentum.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isRegister) {
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it; error = null },
                            label = { Text("Your name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            enabled = !loading
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; error = null },
                        label = { Text("Email address") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        enabled = !loading
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; error = null },
                        label = { Text("Password") },
                        visualTransformation = if (passwordVisible) VisualTransformation.None
                            else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            TextButton(
                                onClick = { passwordVisible = !passwordVisible },
                                enabled = !loading
                            ) {
                                Text(if (passwordVisible) "Hide" else "Show")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        enabled = !loading
                    )
                    error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Button(
                        onClick = {
                            val cleanEmail = email.trim()
                            val validEmail = cleanEmail.contains("@") &&
                                cleanEmail.substringAfter("@").contains(".")
                            when {
                                !validEmail -> error = "Enter a valid email address."
                                password.length < 8 -> error = "Password must contain at least 8 characters."
                                isRegister && displayName.isBlank() -> error = "Enter your name."
                                appDependencies == null -> error = "LifeQuest is still starting. Please try again."
                                else -> {
                                    loading = true
                                    error = null
                                    scope.launch {
                                        try {
                                            val newAccount = isRegister
                                            if (newAccount) {
                                                appDependencies.authRepository.register(
                                                    displayName.trim(),
                                                    cleanEmail,
                                                    password
                                                )
                                            }
                                            appDependencies.authRepository.login(cleanEmail, password)
                                            OfflineProofQueue.schedule(context)
                                            val onboardingNeeded = if (newAccount) {
                                                true
                                            } else {
                                                try {
                                                    !appDependencies.profileRepository.getProfile().onboardingCompleted
                                                } catch (profileError: HttpException) {
                                                    if (profileError.code() == 400 || profileError.code() == 404) true
                                                    else throw profileError
                                                }
                                            }
                                            onAuthenticated(onboardingNeeded)
                                        } catch (exception: Exception) {
                                            error = exception.toUserMessage()
                                        } finally {
                                            loading = false
                                        }
                                    }
                                }
                            }
                        },
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.height(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(if (isRegister) "Create account" else "Sign in")
                        }
                    }
                    TextButton(
                        onClick = {
                            isRegister = !isRegister
                            error = null
                        },
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (isRegister) "Already have an account? Sign in"
                            else "New to LifeQuest? Create an account"
                        )
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
            Text(
                "Small steps. Real growth.",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

private fun Exception.toUserMessage(): String = when (this) {
    is HttpException -> when (code()) {
        400, 401 -> "Email or password is incorrect. Check your details and try again."
        409 -> "An account with this email already exists. Sign in instead."
        in 500..599 -> "LifeQuest is temporarily unavailable. Please try again shortly."
        else -> "We couldn't complete that request. Please try again."
    }
    is IOException -> "Couldn't connect to LifeQuest. Check your internet connection and try again."
    else -> "Something went wrong. Please try again."
}
