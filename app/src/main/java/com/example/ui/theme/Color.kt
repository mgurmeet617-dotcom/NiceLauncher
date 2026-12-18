package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.model.AccentTheme

// Core Obsidian & Frosted Surfaces
val ObsidianDeep = Color(0xFF070B14)
val ObsidianSurface = Color(0xFF0E1626)
val ObsidianContainer = Color(0xFF172236)
val ObsidianContainerHigh = Color(0xFF1F2D45)
val IceWhite = Color(0xFFF4F8FF)
val SlateMuted = Color(0xFF9FB0C8)
val SubtleBorderDark = Color(0x33FFFFFF)

// Light Glass Surfaces
val MistSurface = Color(0xFFF3F7FC)
val MistContainer = Color(0xFFE6EEF8)
val MistContainerHigh = Color(0xFFD9E5F4)
val InkDeep = Color(0xFF0B1324)
val InkMuted = Color(0xFF4C5D77)
val SubtleBorderLight = Color(0x260B1324)

// Accent Palettes
val CyanPrimary = Color(0xFF38BDF8)
val CyanOnPrimary = Color(0xFF042233)
val CyanContainer = Color(0xFF0C4A6E)
val CyanLightPrimary = Color(0xFF0284C7)

val AmberPrimary = Color(0xFFFBBF24)
val AmberOnPrimary = Color(0xFF2B1B00)
val AmberContainer = Color(0xFF78350F)
val AmberLightPrimary = Color(0xFFD97706)

val EmeraldPrimary = Color(0xFF34D399)
val EmeraldOnPrimary = Color(0xFF022C22)
val EmeraldContainer = Color(0xFF065F46)
val EmeraldLightPrimary = Color(0xFF059669)

val CoralPrimary = Color(0xFFFB7185)
val CoralOnPrimary = Color(0xFF380614)
val CoralContainer = Color(0xFF881337)
val CoralLightPrimary = Color(0xFFE11D48)

fun accentPreviewColor(accent: AccentTheme): Color = when (accent) {
    AccentTheme.CYAN -> CyanPrimary
    AccentTheme.AMBER -> AmberPrimary
    AccentTheme.EMERALD -> EmeraldPrimary
    AccentTheme.CORAL -> CoralPrimary
}

fun buildDarkColorScheme(accent: AccentTheme): ColorScheme {
    val (primary, onPrimary, container, secondary) = when (accent) {
        AccentTheme.CYAN -> Quad(CyanPrimary, CyanOnPrimary, CyanContainer, AmberPrimary)
        AccentTheme.AMBER -> Quad(AmberPrimary, AmberOnPrimary, AmberContainer, CyanPrimary)
        AccentTheme.EMERALD -> Quad(EmeraldPrimary, EmeraldOnPrimary, EmeraldContainer, CyanPrimary)
        AccentTheme.CORAL -> Quad(CoralPrimary, CoralOnPrimary, CoralContainer, AmberPrimary)
    }
    return darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = container,
        onPrimaryContainer = IceWhite,
        secondary = secondary,
        onSecondary = ObsidianDeep,
        background = ObsidianDeep,
        onBackground = IceWhite,
        surface = ObsidianSurface,
        onSurface = IceWhite,
        surfaceVariant = ObsidianContainer,
        onSurfaceVariant = SlateMuted,
        surfaceContainer = ObsidianContainer,
        surfaceContainerHigh = ObsidianContainerHigh,
        outline = SubtleBorderDark,
        error = Color(0xFFF87171),
        onError = Color(0xFF3B0808)
    )
}

fun buildLightColorScheme(accent: AccentTheme): ColorScheme {
    val (primary, container, secondary) = when (accent) {
        AccentTheme.CYAN -> Triple(CyanLightPrimary, Color(0xFFE0F2FE), AmberLightPrimary)
        AccentTheme.AMBER -> Triple(AmberLightPrimary, Color(0xFFFEF3C7), CyanLightPrimary)
        AccentTheme.EMERALD -> Triple(EmeraldLightPrimary, Color(0xFFD1FAE5), CyanLightPrimary)
        AccentTheme.CORAL -> Triple(CoralLightPrimary, Color(0xFFFFE4E6), AmberLightPrimary)
    }
    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = container,
        onPrimaryContainer = InkDeep,
        secondary = secondary,
        onSecondary = Color.White,
        background = MistSurface,
        onBackground = InkDeep,
        surface = MistSurface,
        onSurface = InkDeep,
        surfaceVariant = MistContainer,
        onSurfaceVariant = InkMuted,
        surfaceContainer = MistContainer,
        surfaceContainerHigh = MistContainerHigh,
        outline = SubtleBorderLight,
        error = Color(0xFFDC2626),
        onError = Color.White
    )
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

data class ShutterColorPalette(
    val container: Color,
    val tileSurface: Color,
    val content: Color,
    val accent: Color,
    val border: Color,
    val swatch: Color
)

fun shutterPaletteFor(color: com.example.model.ShutterBarColor): ShutterColorPalette = when (color) {
    com.example.model.ShutterBarColor.MIDNIGHT -> ShutterColorPalette(
        container = Color(0xFF0B1426),
        tileSurface = Color(0xFF182846),
        content = Color(0xFFF4F8FF),
        accent = Color(0xFF38BDF8),
        border = Color(0x38FFFFFF),
        swatch = Color(0xFF162747)
    )
    com.example.model.ShutterBarColor.OCEAN_CYAN -> ShutterColorPalette(
        container = Color(0xFF062C3E),
        tileSurface = Color(0xFF0C4A66),
        content = Color(0xFFECFEFF),
        accent = Color(0xFF22D3EE),
        border = Color(0x4D67E8F9),
        swatch = Color(0xFF0891B2)
    )
    com.example.model.ShutterBarColor.ROYAL_INDIGO -> ShutterColorPalette(
        container = Color(0xFF1B153B),
        tileSurface = Color(0xFF302668),
        content = Color(0xFFF5F3FF),
        accent = Color(0xFFA78BFA),
        border = Color(0x4DC4B5FD),
        swatch = Color(0xFF6366F1)
    )
    com.example.model.ShutterBarColor.EMERALD_TEAL -> ShutterColorPalette(
        container = Color(0xFF052B22),
        tileSurface = Color(0xFF0C4D3D),
        content = Color(0xFFECFDF5),
        accent = Color(0xFF34D399),
        border = Color(0x4D6EE7B7),
        swatch = Color(0xFF10B981)
    )
    com.example.model.ShutterBarColor.SUNSET_AMBER -> ShutterColorPalette(
        container = Color(0xFF331B06),
        tileSurface = Color(0xFF5C320B),
        content = Color(0xFFFFFBEB),
        accent = Color(0xFFFBBF24),
        border = Color(0x4DFDE68A),
        swatch = Color(0xFFD97706)
    )
    com.example.model.ShutterBarColor.CRIMSON_ROSE -> ShutterColorPalette(
        container = Color(0xFF380B1C),
        tileSurface = Color(0xFF661634),
        content = Color(0xFFFFF1F2),
        accent = Color(0xFFFB7185),
        border = Color(0x4DFDA4AF),
        swatch = Color(0xFFE11D48)
    )
    com.example.model.ShutterBarColor.CARBON_DARK -> ShutterColorPalette(
        container = Color(0xFF101114),
        tileSurface = Color(0xFF22242A),
        content = Color(0xFFF9FAFB),
        accent = Color(0xFFE5E7EB),
        border = Color(0x38FFFFFF),
        swatch = Color(0xFF26282E)
    )
    com.example.model.ShutterBarColor.FROST_LIGHT -> ShutterColorPalette(
        container = Color(0xFFF1F5FB),
        tileSurface = Color(0xFFDCE6F5),
        content = Color(0xFF0F172A),
        accent = Color(0xFF0284C7),
        border = Color(0x380F172A),
        swatch = Color(0xFFE2E8F0)
    )
}

