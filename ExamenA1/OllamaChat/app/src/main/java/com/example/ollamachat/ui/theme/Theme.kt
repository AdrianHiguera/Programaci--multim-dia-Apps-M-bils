package com.example.ollamachat.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = HoneyDarkPrimary,
    onPrimary = HoneyDarkOnPrimary,
    primaryContainer = HoneyDarkPrimaryContainer,
    onPrimaryContainer = HoneyDarkOnPrimaryContainer,
    secondary = HoneyDarkSecondary,
    onSecondary = HoneyDarkOnSecondary,
    secondaryContainer = HoneyDarkSecondaryContainer,
    onSecondaryContainer = HoneyDarkOnSecondaryContainer,
    tertiary = HoneyDarkTertiary,
    onTertiary = HoneyDarkOnTertiary,
    tertiaryContainer = HoneyDarkTertiaryContainer,
    onTertiaryContainer = HoneyDarkOnTertiaryContainer,
)

private val LightColorScheme = lightColorScheme(
    primary = HoneyLightPrimary,
    onPrimary = HoneyLightOnPrimary,
    primaryContainer = HoneyLightPrimaryContainer,
    onPrimaryContainer = HoneyLightOnPrimaryContainer,
    secondary = HoneyLightSecondary,
    onSecondary = HoneyLightOnSecondary,
    secondaryContainer = HoneyLightSecondaryContainer,
    onSecondaryContainer = HoneyLightOnSecondaryContainer,
    tertiary = HoneyLightTertiary,
    onTertiary = HoneyLightOnTertiary,
    tertiaryContainer = HoneyLightTertiaryContainer,
    onTertiaryContainer = HoneyLightOnTertiaryContainer,
)

@Composable
fun OllamaChatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}
