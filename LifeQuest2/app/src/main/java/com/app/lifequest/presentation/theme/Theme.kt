package com.app.lifequest.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme

private val DarkColorScheme = darkColorScheme(
    primary = QuestIndigo,
    onPrimary = QuestSurface,
    secondary = QuestMint,
    onSecondary = QuestInk,
    background = Color(0xFF11121B),
    onBackground = Color(0xFFF5F5FA),
    surface = Color(0xFF1B1D29),
    onSurface = Color(0xFFF5F5FA),
    surfaceVariant = Color(0xFF292B39),
    onSurfaceVariant = Color(0xFFC2C3D0),
    error = Color(0xFFFFB4AB)
)

private val LightColorScheme = lightColorScheme(
    primary = QuestIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9E7FF),
    onPrimaryContainer = Color(0xFF21176E),
    secondary = QuestMint,
    onSecondary = Color.White,
    background = QuestCanvas,
    onBackground = QuestInk,
    surface = QuestSurface,
    onSurface = QuestInk,
    surfaceVariant = Color(0xFFF0F0F7),
    onSurfaceVariant = QuestMuted,
    outline = QuestBorder,
    error = QuestError
)

@Composable
fun LifeQuestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
