package com.app.lifequest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.app.lifequest.data.dto.remote.network.TokenStorage
import com.app.lifequest.data.local.LifeQuestDatabase
import com.app.lifequest.data.local.OfflineProofQueue
import com.app.lifequest.presentation.screens.auth.AuthScreen
import com.app.lifequest.presentation.screens.home.HomeScreen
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
                if (authenticated) {
                    HomeScreen(onLogout = {
                        TokenStorage.clear()
                        authenticated = false
                    })
                } else {
                    AuthScreen(onAuthenticated = { OfflineProofQueue.schedule(applicationContext); authenticated = true })
                }
            }
        }
    }
}
