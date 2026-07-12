package com.tankapp.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val TankLightColorScheme = lightColorScheme(
    primary = TankColors.Accent,
    onPrimary = TankColors.White,
    secondary = TankColors.AccentSurface,
    onSecondary = TankColors.Accent,
    background = TankColors.White,
    onBackground = TankColors.TextPrimary,
    surface = TankColors.White,
    onSurface = TankColors.TextPrimary,
    error = TankColors.WarnText,
)

/**
 * The prototype is a single, deliberately light-only design (no dark mode
 * tokens were specified in the handoff). We honour that: [isSystemInDarkTheme]
 * is intentionally unused today, left as the seam for a future dark theme.
 */
@Composable
fun TankAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TankLightColorScheme,
        content = content,
    )
}
