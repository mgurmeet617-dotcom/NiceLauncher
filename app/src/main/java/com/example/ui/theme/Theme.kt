package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.example.model.AccentTheme
import com.example.model.GlassThemeMode

@Composable
fun VayuLauncherTheme(
    accentTheme: AccentTheme = AccentTheme.CYAN,
    glassThemeMode: GlassThemeMode = GlassThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (glassThemeMode) {
        GlassThemeMode.DARK -> true
        GlassThemeMode.LIGHT -> false
        GlassThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) {
        buildDarkColorScheme(accentTheme)
    } else {
        buildLightColorScheme(accentTheme)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VayuTypography,
        content = content
    )
}
