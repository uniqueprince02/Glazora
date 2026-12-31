package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.GlazoraTheme

/**
 * Full-bleed animated-feel dark gradient backdrop with luminous atmospheric orbs
 * tailored to the active Glazora glass theme. Uses real RenderEffect blur on Android 12+
 * and soft radial gradient fallbacks on older versions.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = GlazoraTheme.glass
    val supportsRealBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(glass.bgTop, glass.bgMid, glass.bgBottom)
                )
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(if (supportsRealBlur) Modifier.blur(70.dp) else Modifier)
        ) {
            // Top-left cyan/teal luminous orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbA.copy(alpha = 0.30f), Color.Transparent),
                    center = Offset(size.width * 0.16f, size.height * 0.12f),
                    radius = size.minDimension * 0.72f
                ),
                radius = size.minDimension * 0.72f,
                center = Offset(size.width * 0.16f, size.height * 0.12f)
            )
            // Mid-right indigo/violet orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbB.copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.36f),
                    radius = size.minDimension * 0.68f
                ),
                radius = size.minDimension * 0.68f,
                center = Offset(size.width * 0.88f, size.height * 0.36f)
            )
            // Bottom-left deep ambient orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbC.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(size.width * 0.28f, size.height * 0.86f),
                    radius = size.minDimension * 0.65f
                ),
                radius = size.minDimension * 0.65f,
                center = Offset(size.width * 0.28f, size.height * 0.86f)
            )
        }

        content()
    }
}

/**
 * Translucent liquid glass panel with vertical frosted fill, luminous gradient border,
 * delicate top specular reflection highlight, and soft depth shadow.
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 10.dp,
    accentTint: Color? = null,
    fillAlphaTop: Float = 0.15f,
    fillAlphaBottom: Float = 0.05f,
    borderAlphaTop: Float = 0.38f,
    borderAlphaBottom: Float = 0.10f,
    content: @Composable BoxScope.() -> Unit
) {
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val tintTop = accentTint?.copy(alpha = fillAlphaTop * 0.7f) ?: GlassWhite.copy(alpha = fillAlphaTop)
    val tintBottom = accentTint?.copy(alpha = fillAlphaBottom * 0.45f) ?: GlassWhite.copy(alpha = fillAlphaBottom)

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.55f),
                spotColor = (accentTint ?: Color.Black).copy(alpha = 0.28f)
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(tintTop, GlassWhite.copy(alpha = fillAlphaTop * 0.55f), tintBottom),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
            .drawWithContent {
                drawContent()
                // Crisp top specular reflection sheen
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            GlassWhite.copy(alpha = 0.20f),
                            GlassWhite.copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.42f
                    ),
                    topLeft = Offset(1f, 1f),
                    size = Size(size.width - 2f, size.height * 0.42f),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        GlassWhite.copy(alpha = borderAlphaTop),
                        (accentTint ?: GlassWhite).copy(alpha = (borderAlphaTop + borderAlphaBottom) * 0.4f),
                        GlassWhite.copy(alpha = borderAlphaBottom)
                    ),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                ),
                shape = shape
            ),
        content = content
    )
}
