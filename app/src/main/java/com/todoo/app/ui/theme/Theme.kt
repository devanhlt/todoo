package com.todoo.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TodooColorScheme = lightColorScheme(
    primary = MintPurpleDark,
    onPrimary = Color.White,
    primaryContainer = MintPurple,
    onPrimaryContainer = TextPrimary,
    secondary = MintYellowDark,
    onSecondary = TextPrimary,
    secondaryContainer = MintYellow,
    onSecondaryContainer = TextPrimary,
    background = SurfaceCream,
    onBackground = TextPrimary,
    surface = Color.White,
    onSurface = TextPrimary,
    surfaceVariant = MintYellow.copy(alpha = 0.45f),
    onSurfaceVariant = TextSecondary,
    outline = MintPurple.copy(alpha = 0.5f),
)

@Composable
fun TodooTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TodooColorScheme,
        typography = TodooTypography,
        content = content,
    )
}
