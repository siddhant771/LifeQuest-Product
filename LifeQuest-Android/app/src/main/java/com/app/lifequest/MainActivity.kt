package com.app.lifequest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.CircularProgressIndicator
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.app.lifequest.data.dto.remote.network.TokenStorage
import com.app.lifequest.data.local.OfflineProofQueue
import com.app.lifequest.data.di.AppDependencies
import com.app.lifequest.data.di.LocalAppDependencies
import com.app.lifequest.presentation.screens.auth.AuthScreen
import com.app.lifequest.presentation.screens.home.HomeScreen
import com.app.lifequest.presentation.screens.profiles.ProfileScreen
import com.app.lifequest.presentation.theme.LifeQuestTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var appDependencies: AppDependencies

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalAppDependencies provides appDependencies) {
              LifeQuestTheme {
                var authenticated by remember {
                    mutableStateOf(!TokenStorage.getAccessToken().isNullOrBlank())
                }
                var needsOnboarding by remember { mutableStateOf(false) }
                var checkingProfile by remember { mutableStateOf(authenticated) }
                val sessionUserId = if (authenticated) {
                    TokenStorage.getUserId().orEmpty().ifBlank { "legacy-session" }
                } else {
                    "signed-out"
                }
                val sessionViewModelOwner = remember(sessionUserId) {
                    object : ViewModelStoreOwner, HasDefaultViewModelProviderFactory {
                        override val viewModelStore = ViewModelStore()
                        override val defaultViewModelProviderFactory
                            get() = this@MainActivity.defaultViewModelProviderFactory
                        override val defaultViewModelCreationExtras: CreationExtras
                            get() = this@MainActivity.defaultViewModelCreationExtras
                    }
                }
                DisposableEffect(sessionViewModelOwner) {
                    onDispose { sessionViewModelOwner.viewModelStore.clear() }
                }

                LaunchedEffect(authenticated, sessionUserId) {
                    if (authenticated) {
                        checkingProfile = true
                        try {
                            needsOnboarding = !appDependencies.profileRepository.getProfile().onboardingCompleted
                        } catch (error: retrofit2.HttpException) {
                            when (error.code()) {
                                400, 404 -> needsOnboarding = true
                                401 -> {
                                    TokenStorage.clear()
                                    needsOnboarding = false
                                    authenticated = false
                                }
                            }
                        } catch (_: Exception) {
                            // Keep the signed-in home available when profile lookup is temporarily offline.
                        } finally {
                            checkingProfile = false
                        }
                    } else {
                        checkingProfile = false
                    }
                }

                if (authenticated) {
                    CompositionLocalProvider(LocalViewModelStoreOwner provides sessionViewModelOwner) {
                        val profileViewModel: com.app.lifequest.presentation.screens.profiles.ProfileViewModel = hiltViewModel()

                        if (checkingProfile) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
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
}
