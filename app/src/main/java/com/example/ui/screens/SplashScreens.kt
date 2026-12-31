package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlazoraBrandLogo
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.GlazoraTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Step 1 of Launch Flow: Prince Developz 3D Die Splash (5.6 seconds)
 * Renders natively in Jetpack Compose with exact geometry, Cinzel font,
 * and bounce/fanfare audio effects — zero Chromium WebView crashes.
 */
@Composable
fun DeveloperSplashScreen(
    onFinished: () -> Unit
) {
    val latestOnFinished by rememberUpdatedState(onFinished)
    var hasFinished by remember { mutableStateOf(false) }

    val finishOnce = remember {
        {
            if (!hasFinished) {
                hasFinished = true
                latestOnFinished()
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(5600L)
        finishOnce()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("developer_splash_screen")
    ) {
        NativePrinceDevelopzDieSplash()

        // Subtle glass skip pill in top-right safe area
        GlassPanel(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 12.dp, end = 16.dp)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .clickable(onClick = finishOnce)
                .testTag("skip_developer_splash_button"),
            cornerRadius = 50.dp,
            elevation = 4.dp,
            fillAlphaTop = 0.14f,
            fillAlphaBottom = 0.06f
        ) {
            Text(
                text = stringResource(R.string.skip_splash),
                style = MaterialTheme.typography.labelLarge,
                color = GlassWhite.copy(alpha = 0.88f),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }
}

/**
 * Step 2 of Launch Flow: App Splash
 * "Glazora" wordmark on a dark gradient, glass tile sliding into place with a
 * diagonal light sweep, tagline "Your screen, in glass", advancing after 1.5 seconds.
 */
@Composable
fun AppSplashScreen(
    onFinished: () -> Unit
) {
    val glass = GlazoraTheme.glass
    val latestOnFinished by rememberUpdatedState(onFinished)
    val tileOffsetY = remember { Animatable(48f) }
    val tileScale = remember { Animatable(0.80f) }
    val contentAlpha = remember { Animatable(0f) }
    val sweepProgress = remember { Animatable(-0.6f) }

    LaunchedEffect(Unit) {
        launch {
            tileOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            tileScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            contentAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            delay(180L)
            sweepProgress.animateTo(1.5f, animationSpec = tween(820, easing = FastOutSlowInEasing))
        }
        delay(1500L)
        latestOnFinished()
    }

    LiquidGlassBackdrop(
        modifier = Modifier
            .fillMaxSize()
            .testTag("app_splash_screen")
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GlassPanel(
                modifier = Modifier
                    .offset { IntOffset(0, tileOffsetY.value.roundToInt()) }
                    .graphicsLayer {
                        scaleX = tileScale.value
                        scaleY = tileScale.value
                        alpha = contentAlpha.value
                    }
                    .size(116.dp)
                    .drawWithContent {
                        drawContent()
                        val sweepX = size.width * sweepProgress.value
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    GlassWhite.copy(alpha = 0.42f),
                                    Color.Transparent
                                ),
                                start = Offset(sweepX - 40f, 0f),
                                end = Offset(sweepX + 40f, size.height)
                            )
                        )
                    },
                cornerRadius = 30.dp,
                elevation = 20.dp,
                accentTint = glass.accent,
                fillAlphaTop = 0.22f,
                fillAlphaBottom = 0.06f
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    GlazoraBrandLogo(size = 76.dp)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = CinzelFontFamily,
                    fontSize = 38.sp,
                    letterSpacing = 5.sp
                ),
                color = glass.textPrimary,
                modifier = Modifier.alpha(contentAlpha.value)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.bodyLarge.copy(
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = glass.accent.copy(alpha = 0.90f),
                modifier = Modifier.alpha(contentAlpha.value)
            )
        }

        Text(
            text = "v${BuildConfig.VERSION_NAME} · ${stringResource(R.string.developer_name)}",
            style = MaterialTheme.typography.labelSmall,
            color = glass.textMuted.copy(alpha = 0.72f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 28.dp)
                .alpha(contentAlpha.value)
        )
    }
}
