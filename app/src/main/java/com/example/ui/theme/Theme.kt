package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class GlassThemePreset(val storageKey: String, val displayName: String) {
    MIDNIGHT("midnight", "Midnight Obsidian"),
    AURORA("aurora", "Aurora Glass"),
    COBALT("cobalt", "Deep Cobalt");

    companion object {
        fun fromKey(key: String?): GlassThemePreset =
            entries.firstOrNull { it.storageKey == key } ?: MIDNIGHT
    }
}

@Immutable
data class GlassTokens(
    val preset: GlassThemePreset,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val orbA: Color,
    val orbB: Color,
    val orbC: Color,
    val accent: Color,
    val secondary: Color,
    val panelFillTop: Color = GlassWhite.copy(alpha = 0.14f),
    val panelFillBottom: Color = GlassWhite.copy(alpha = 0.04f),
    val panelBorderTop: Color = GlassWhite.copy(alpha = 0.34f),
    val panelBorderBottom: Color = GlassWhite.copy(alpha = 0.09f),
    val navBarBg: Color = Color(0xCC070C1A),
    val topHighlight: Color = GlassWhite.copy(alpha = 0.24f),
    val textPrimary: Color = GlassTextPrimary,
    val textSecondary: Color = GlassTextSecondary,
    val textMuted: Color = GlassTextMuted
)

val MidnightTokens = GlassTokens(
    preset = GlassThemePreset.MIDNIGHT,
    bgTop = MidnightBgTop,
    bgMid = MidnightBgMid,
    bgBottom = MidnightBgBottom,
    orbA = MidnightOrbA,
    orbB = MidnightOrbB,
    orbC = MidnightOrbC,
    accent = MidnightAccent,
    secondary = MidnightSecondary,
    navBarBg = Color(0xD9070C1A)
)

val AuroraTokens = GlassTokens(
    preset = GlassThemePreset.AURORA,
    bgTop = AuroraBgTop,
    bgMid = AuroraBgMid,
    bgBottom = AuroraBgBottom,
    orbA = AuroraOrbA,
    orbB = AuroraOrbB,
    orbC = AuroraOrbC,
    accent = AuroraAccent,
    secondary = AuroraSecondary,
    navBarBg = Color(0xD9071322)
)

val CobaltTokens = GlassTokens(
    preset = GlassThemePreset.COBALT,
    bgTop = CobaltBgTop,
    bgMid = CobaltBgMid,
    bgBottom = CobaltBgBottom,
    orbA = CobaltOrbA,
    orbB = CobaltOrbB,
    orbC = CobaltOrbC,
    accent = CobaltAccent,
    secondary = CobaltSecondary,
    navBarBg = Color(0xD908112B)
)

val LocalGlassTokens = staticCompositionLocalOf { MidnightTokens }

object GlazoraTheme {
    val glass: GlassTokens
        @Composable get() = LocalGlassTokens.current
}

private val GlazoraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun GlazoraAppTheme(
    preset: GlassThemePreset = GlassThemePreset.MIDNIGHT,
    content: @Composable () -> Unit
) {
    val tokens = when (preset) {
        GlassThemePreset.MIDNIGHT -> MidnightTokens
        GlassThemePreset.AURORA -> AuroraTokens
        GlassThemePreset.COBALT -> CobaltTokens
    }

    val colorScheme = darkColorScheme(
        primary = tokens.accent,
        onPrimary = tokens.bgBottom,
        secondary = tokens.secondary,
        onSecondary = tokens.bgBottom,
        tertiary = GlassGold,
        background = tokens.bgMid,
        onBackground = tokens.textPrimary,
        surface = tokens.bgTop,
        onSurface = tokens.textPrimary,
        surfaceVariant = GlassWhite.copy(alpha = 0.08f),
        onSurfaceVariant = tokens.textSecondary,
        outline = tokens.panelBorderTop,
        outlineVariant = tokens.panelBorderBottom,
        error = GlassRose
    )

    CompositionLocalProvider(LocalGlassTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GlazoraTypography,
            shapes = GlazoraShapes,
            content = content
        )
    }
}
