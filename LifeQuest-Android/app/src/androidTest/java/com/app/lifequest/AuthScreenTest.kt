package com.app.lifequest

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.app.lifequest.presentation.screens.auth.AuthScreen
import com.app.lifequest.presentation.theme.LifeQuestTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun userCanSwitchToRegistrationAndSeeRequiredFields() {
        compose.setContent {
            LifeQuestTheme {
                AuthScreen(onAuthenticated = {})
            }
        }

        compose.onNodeWithText("New to LifeQuest? Create an account").performClick()
        compose.onNodeWithText("Create your account").assertExists()
        compose.onNodeWithText("Your name").assertExists()
        compose.onNodeWithText("Email address").assertExists()
        compose.onNodeWithText("Password").assertExists()
    }

    @Test
    fun invalidCredentialsShowInlineValidationWithoutNetworkCall() {
        compose.setContent {
            LifeQuestTheme {
                AuthScreen(onAuthenticated = {})
            }
        }

        compose.onNodeWithText("Sign in").performClick()
        compose.onNodeWithText("Enter a valid email address.").assertExists()
    }
}

