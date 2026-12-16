package com.lpnu.smartlamp.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = LampAmber,
    secondary = Color(0xFF80CBC4),
    tertiary = AiPurple,
    background = Color(0xFF15130F),
    surface = Color(0xFF15130F),
    surfaceVariant = Color(0xFF2A2620),
    error = AlarmRed,
)

private val LightColors = lightColorScheme(
    primary = Color(0xFFB26A00),
    secondary = Color(0xFF00796B),
    tertiary = Color(0xFF8E24AA),
    background = Color(0xFFFFFBF3),
    surface = Color(0xFFFFFBF3),
    surfaceVariant = Color(0xFFF3EBDD),
    error = AlarmRed,
)

@Composable
fun SmartLampTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
