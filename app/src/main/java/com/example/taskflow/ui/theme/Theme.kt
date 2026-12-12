package com.example.taskflow.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightScheme = lightColorScheme(
    primary = Evergreen,
    onPrimary = OnEvergreen,
    primaryContainer = Mint,
    onPrimaryContainer = OnMint,
    secondary = Terracotta,
    onSecondary = OnTerracotta,
    secondaryContainer = Peach,
    onSecondaryContainer = OnPeach,
    tertiary = Sand,
    onTertiary = OnEvergreen,
    tertiaryContainer = SandLight,
    onTertiaryContainer = OnPeach,
    background = Cream,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Mist,
    onSurfaceVariant = Stone,
    outline = Pencil,
    outlineVariant = Chalk,
    error = ErrorRed,
    onError = OnEvergreen,
    errorContainer = Peach,
    onErrorContainer = OnPeach,
    surfaceTint = Evergreen,
    surfaceContainerLowest = OnEvergreen,
    surfaceContainerLow = Color(0xFFFAF7F0),
    surfaceContainer = Color(0xFFF1EDE3),
    surfaceContainerHigh = Color(0xFFEBE6DB),
    surfaceContainerHighest = Color(0xFFE4DFD4)
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF8ED8BF),
    onPrimary = Color(0xFF003829),
    primaryContainer = Color(0xFF14523F),
    onPrimaryContainer = Color(0xFFA9F5DB),
    secondary = Color(0xFFFFB59E),
    onSecondary = Color(0xFF5A1B08),
    secondaryContainer = Color(0xFF7A2E16),
    onSecondaryContainer = Peach,
    tertiary = Color(0xFFE3C46E),
    onTertiary = Color(0xFF3B2F00),
    tertiaryContainer = Color(0xFF574500),
    onTertiaryContainer = SandLight,
    background = Bark,
    onBackground = NightInk,
    surface = NightPaper,
    onSurface = NightInk,
    surfaceVariant = Color(0xFF494740),
    onSurfaceVariant = Color(0xFFD0CBC0),
    outline = Color(0xFF999488),
    outlineVariant = Color(0xFF494740),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    surfaceTint = Color(0xFF8ED8BF),
    surfaceContainerLowest = Color(0xFF0C0E09),
    surfaceContainerLow = Color(0xFF15170F),
    surfaceContainer = Color(0xFF1D2019),
    surfaceContainerHigh = Color(0xFF272A23),
    surfaceContainerHighest = Color(0xFF32352E)
)

@Composable
fun TaskFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = AppTypography,
        content = content
    )
}
