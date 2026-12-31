package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.GlazoraTheme

/**
 * Unique Glazora brand emblem: layered tilted translucent liquid glass tiles
 * matching the custom adaptive launcher icon.
 */
@Composable
fun GlazoraBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp
) {
    val glass = GlazoraTheme.glass

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val radius = w * 0.22f

        // Subtle luminous halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glass.accent.copy(alpha = 0.34f), Color.Transparent),
                center = center,
                radius = w * 0.6f
            ),
            radius = w * 0.6f,
            center = center
        )

        // Back tilted glass pane
        rotate(degrees = -12f, pivot = center) {
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(glass.accent.copy(alpha = 0.85f), glass.secondary.copy(alpha = 0.7f)),
                    start = Offset(w * 0.14f, h * 0.14f),
                    end = Offset(w * 0.86f, h * 0.86f)
                ),
                topLeft = Offset(w * 0.17f, h * 0.18f),
                size = Size(w * 0.66f, h * 0.64f),
                cornerRadius = CornerRadius(radius, radius)
            )
        }

        // Front frosted glass tile
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    GlassWhite.copy(alpha = 0.52f),
                    glass.accent.copy(alpha = 0.22f),
                    Color(0x330F172A)
                ),
                start = Offset(w * 0.14f, h * 0.20f),
                end = Offset(w * 0.86f, h * 0.84f)
            ),
            topLeft = Offset(w * 0.14f, h * 0.20f),
            size = Size(w * 0.72f, h * 0.60f),
            cornerRadius = CornerRadius(radius, radius)
        )

        // Highlight border on front pane
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    GlassWhite.copy(alpha = 0.92f),
                    glass.accent.copy(alpha = 0.4f),
                    GlassWhite.copy(alpha = 0.25f)
                )
            ),
            topLeft = Offset(w * 0.14f, h * 0.20f),
            size = Size(w * 0.72f, h * 0.60f),
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = w * 0.028f)
        )

        // Inner modular widget blocks
        drawRoundRect(
            color = GlassWhite.copy(alpha = 0.92f),
            topLeft = Offset(w * 0.24f, h * 0.34f),
            size = Size(w * 0.24f, h * 0.32f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )
        drawRoundRect(
            color = glass.accent.copy(alpha = 0.88f),
            topLeft = Offset(w * 0.55f, h * 0.36f),
            size = Size(w * 0.21f, h * 0.11f),
            cornerRadius = CornerRadius(w * 0.055f, w * 0.055f)
        )
        drawRoundRect(
            color = glass.secondary.copy(alpha = 0.78f),
            topLeft = Offset(w * 0.55f, h * 0.52f),
            size = Size(w * 0.16f, h * 0.11f),
            cornerRadius = CornerRadius(w * 0.055f, w * 0.055f)
        )
    }
}
