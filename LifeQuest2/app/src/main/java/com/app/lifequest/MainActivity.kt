package com.app.lifequest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.app.lifequest.data.dto.remote.network.TokenStorage
import com.app.lifequest.data.local.LifeQuestDatabase
import com.app.lifequest.data.local.OfflineProofQueue
import com.app.lifequest.data.dto.remote.network.NetworkModule
import com.app.lifequest.presentation.screens.auth.AuthScreen
import com.app.lifequest.presentation.screens.home.HomeScreen
import com.app.lifequest.presentation.screens.profiles.ProfileScreen
import com.app.lifequest.presentation.screens.profiles.ProfileViewModel
import com.app.lifequest.presentation.theme.LifeQuestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TokenStorage.initialize(applicationContext)
        LifeQuestDatabase.initialize(applicationContext)
        OfflineProofQueue.schedule(applicationContext)
        enableEdgeToEdge()
        setContent {
            LifeQuestTheme {
                var authenticated by remember {
                    mutableStateOf(!TokenStorage.getAccessToken().isNullOrBlank())
                }
                var needsOnboarding by remember { mutableStateOf(false) }
                var checkingProfile by remember { mutableStateOf(authenticated) }
                LaunchedEffect(authenticated) {
                    if (authenticated) {
                        checkingProfile = true
                        try {
                            needsOnboarding = !NetworkModule.profileRepository.getProfile().onboardingCompleted
                        } catch (error: retrofit2.HttpException) {
                            if (error.code() == 400 || error.code() == 404) needsOnboarding = true
                        } catch (_: Exception) {
                            // Keep the signed-in home available when profile lookup is temporarily offline.
                        } finally {
                            checkingProfile = false
                        }
                    } else {
                        checkingProfile = false
                    }
                }
                val profileFactory = remember {
                    object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T =
                            ProfileViewModel(NetworkModule.profileRepository) as T
                    }
                }
                val profileViewModel: ProfileViewModel = viewModel(factory = profileFactory)

                if (authenticated) {
                    if (checkingProfile) {
                        androidx.compose.foundation.layout.Box(
                            modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                            contentAlignment = androidx.compose.ui.Alignment.Center
                        ) {
                            androidx.compose.material3.CircularProgressIndicator()
                        }
                    } else if (needsOnboarding) {
                        ProfileScreen(
                            viewModel = profileViewModel,
                            onContinue = { needsOnboarding = false }
                        )
                    } else {
                        HomeScreen(profileViewModel = profileViewModel, onLogout = {
                            TokenStorage.clear()
                            needsOnboarding = false
                            authenticated = false
                        })
                    }
                } else {
                    AuthScreen(onAuthenticated = { onboardingNeeded ->
                        needsOnboarding = onboardingNeeded
                        authenticated = true
                        OfflineProofQueue.schedule(applicationContext)
                    })
                }
            }
        }
    }
}
