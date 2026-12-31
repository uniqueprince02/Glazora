package com.example.ui.screens

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CinzelFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

private data class Vec3(val x: Double, val y: Double, val z: Double)

private enum class DieFaceKind { P, D, CROWN, DOTS }

private data class DieFace(
    val kind: DieFaceKind,
    val color: Color,
    val corners: List<Vec3>, // TL, TR, BR, BL in local cube coordinates (size 2: -1..1)
    val normal: Vec3
)

private val CubeFaces = listOf(
    // Front (+Z): P (#6a24d9)
    DieFace(
        DieFaceKind.P,
        Color(0xFF6A24D9),
        listOf(Vec3(-1.0, -1.0, 1.0), Vec3(1.0, -1.0, 1.0), Vec3(1.0, 1.0, 1.0), Vec3(-1.0, 1.0, 1.0)),
        Vec3(0.0, 0.0, 1.0)
    ),
    // Right (+X): D (#3c127f)
    DieFace(
        DieFaceKind.D,
        Color(0xFF3C127F),
        listOf(Vec3(1.0, -1.0, 1.0), Vec3(1.0, -1.0, -1.0), Vec3(1.0, 1.0, -1.0), Vec3(1.0, 1.0, 1.0)),
        Vec3(1.0, 0.0, 0.0)
    ),
    // Top (-Y in Android screen coords / CSS rotateX(90deg)): Crown (#a66bff)
    DieFace(
        DieFaceKind.CROWN,
        Color(0xFFA66BFF),
        listOf(Vec3(-1.0, -1.0, -1.0), Vec3(1.0, -1.0, -1.0), Vec3(1.0, -1.0, 1.0), Vec3(-1.0, -1.0, 1.0)),
        Vec3(0.0, -1.0, 0.0)
    ),
    // Back (-Z): 3 dots (#6a24d9)
    DieFace(
        DieFaceKind.DOTS,
        Color(0xFF6A24D9),
        listOf(Vec3(1.0, -1.0, -1.0), Vec3(-1.0, -1.0, -1.0), Vec3(-1.0, 1.0, -1.0), Vec3(1.0, 1.0, -1.0)),
        Vec3(0.0, 0.0, -1.0)
    ),
    // Left (-X): 3 dots (#6a24d9)
    DieFace(
        DieFaceKind.DOTS,
        Color(0xFF6A24D9),
        listOf(Vec3(-1.0, -1.0, -1.0), Vec3(-1.0, -1.0, 1.0), Vec3(-1.0, 1.0, 1.0), Vec3(-1.0, 1.0, -1.0)),
        Vec3(-1.0, 0.0, 0.0)
    ),
    // Bottom (+Y): 3 dots (#6a24d9)
    DieFace(
        DieFaceKind.DOTS,
        Color(0xFF6A24D9),
        listOf(Vec3(-1.0, 1.0, 1.0), Vec3(1.0, 1.0, 1.0), Vec3(1.0, 1.0, -1.0), Vec3(-1.0, 1.0, -1.0)),
        Vec3(0.0, 1.0, 0.0)
    )
)

/**
 * Exact native Jetpack Compose + AudioTrack recreation of the user's official
 * `prince-developz-_splash.html`:
 * - Pure #000 stage, 3D bouncing purple die (P, D, Crown, 3-dot faces)
 * - Cinzel 900 `PRINCE DEVELOPZ`, `#c9a8ff` `Building your kingdom`, `#fff -> #8b3dff` bar
 * - Exact bounce square-wave sweeps (0.9s, 1.4s, 1.76s) and triangle fanfare (4.70s+)
 * Runs 100% natively without Chromium WebView so zero renderer crashes can ever occur.
 */
@Composable
fun NativePrinceDevelopzDieSplash(
    modifier: Modifier = Modifier
) {
    var replayKey by remember { mutableIntStateOf(0) }
    val audioCancelled = remember { AtomicBoolean(false) }

    val dropY = remember(replayKey) { Animatable(-700f) }
    val rotX = remember(replayKey) { Animatable(-750f) }
    val rotY = remember(replayKey) { Animatable(-765f) }
    val rotZ = remember(replayKey) { Animatable(360f) }
    val textAlpha = remember(replayKey) { Animatable(0f) }
    val barProgress = remember(replayKey) { Animatable(0f) }

    DisposableEffect(Unit) {
        audioCancelled.set(false)
        onDispose { audioCancelled.set(true) }
    }

    LaunchedEffect(replayKey) {
        val dropEasing = CubicBezierEasing(0.42f, 0f, 1f, 1f)
        val bounceOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
        val rollEasing = CubicBezierEasing(0.2f, 0.6f, 0.3f, 1f)

        // Play exact bounce + fanfare sound effect track
        launch(Dispatchers.Default) {
            playPrinceDevelopzSplashAudio(audioCancelled)
        }

        // Exact CSS drop keyframes over 2000ms
        launch {
            dropY.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 2000
                    (-700f) at 0 using dropEasing
                    0f at 900 using bounceOut
                    (-140f) at 1160 using dropEasing
                    0f at 1400 using bounceOut
                    (-45f) at 1580 using dropEasing
                    0f at 1760
                    (-10f) at 1880
                    0f at 2000
                }
            )
        }

        // Exact CSS roll keyframes over 2000ms
        launch { rotX.animateTo(-28f, tween(2000, easing = rollEasing)) }
        launch { rotY.animateTo(-42f, tween(2000, easing = rollEasing)) }
        launch { rotZ.animateTo(0f, tween(2000, easing = rollEasing)) }

        // Title, subtitle & bar fade in at 2.0s over 0.6s
        launch {
            delay(2000L)
            textAlpha.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        }

        // Loading bar fills from 2.2s to 4.7s
        launch {
            delay(2200L)
            barProgress.animateTo(1f, tween(2500, easing = FastOutSlowInEasing))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                // Allow tap-to-replay if user taps early
                if (barProgress.value < 0.1f && textAlpha.value < 0.1f) {
                    replayKey++
                }
            }
            .testTag("prince_developz_die_splash")
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 3D bouncing purple die
            Canvas(
                modifier = Modifier
                    .padding(bottom = 38.dp)
                    .width(180.dp)
                    .height(180.dp)
                    .offset { IntOffset(0, (dropY.value * 0.55f).roundToInt()) }
            ) {
                drawCube3D(
                    halfSize = 50.dp.toPx(),
                    rxDeg = rotX.value.toDouble(),
                    ryDeg = rotY.value.toDouble(),
                    rzDeg = rotZ.value.toDouble(),
                    cameraDist = 420.dp.toPx()
                )
            }

            Text(
                text = "PRINCE DEVELOPZ",
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 25.sp,
                letterSpacing = 1.5.sp,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.alpha(textAlpha.value)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 72.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Building your kingdom",
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = Color(0xFFC9A8FF),
                modifier = Modifier.alpha(textAlpha.value)
            )

            Box(
                modifier = Modifier
                    .width(220.dp)
                    .height(4.dp)
                    .alpha(textAlpha.value)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF222222))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barProgress.value.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color.White, Color(0xFF8B3DFF))
                            )
                        )
                )
            }
        }
    }
}

private fun rotatePoint(v: Vec3, rx: Double, ry: Double, rz: Double): Vec3 {
    // Rotate Z
    val cz = cos(rz); val sz = sin(rz)
    val x1 = v.x * cz - v.y * sz
    val y1 = v.x * sz + v.y * cz
    val z1 = v.z

    // Rotate Y
    val cy = cos(ry); val sy = sin(ry)
    val x2 = x1 * cy + z1 * sy
    val y2 = y1
    val z2 = -x1 * sy + z1 * cy

    // Rotate X
    val cx = cos(rx); val sx = sin(rx)
    val x3 = x2
    val y3 = y2 * cx - z2 * sx
    val z3 = y2 * sx + z2 * cx

    return Vec3(x3, y3, z3)
}

private fun DrawScope.drawCube3D(
    halfSize: Float,
    rxDeg: Double,
    ryDeg: Double,
    rzDeg: Double,
    cameraDist: Float
) {
    val rx = rxDeg * PI / 180.0
    val ry = ryDeg * PI / 180.0
    val rz = rzDeg * PI / 180.0

    data class ProjectedFace(
        val face: DieFace,
        val pts: List<Offset>,
        val avgZ: Double
    )

    val visible = CubeFaces.mapNotNull { face ->
        val rNorm = rotatePoint(face.normal, rx, ry, rz)
        if (rNorm.z <= -0.05) return@mapNotNull null

        val worldPts = face.corners.map { c ->
            rotatePoint(Vec3(c.x * halfSize, c.y * halfSize, c.z * halfSize), rx, ry, rz)
        }
        val screenPts = worldPts.map { p ->
            val scale = cameraDist / (cameraDist - p.z.toFloat()).coerceAtLeast(10f)
            Offset(center.x + p.x.toFloat() * scale, center.y + p.y.toFloat() * scale)
        }
        ProjectedFace(face, screenPts, worldPts.map { it.z }.average())
    }.sortedBy { it.avgZ }

    fun bilerp(quad: List<Offset>, u: Float, v: Float): Offset {
        // quad: TL(0), TR(1), BR(2), BL(3)
        val topX = quad[0].x + (quad[1].x - quad[0].x) * u
        val topY = quad[0].y + (quad[1].y - quad[0].y) * u
        val botX = quad[3].x + (quad[2].x - quad[3].x) * u
        val botY = quad[3].y + (quad[2].y - quad[3].y) * u
        return Offset(topX + (botX - topX) * v, topY + (botY - topY) * v)
    }

    for (pf in visible) {
        val quad = pf.pts
        val facePath = Path().apply {
            moveTo(quad[0].x, quad[0].y)
            lineTo(quad[1].x, quad[1].y)
            lineTo(quad[2].x, quad[2].y)
            lineTo(quad[3].x, quad[3].y)
            close()
        }
        drawPath(facePath, color = pf.face.color)
        drawPath(facePath, color = Color.Black, style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round))

        val strokePx = (halfSize * 0.25f).coerceAtLeast(4f)
        val whiteStroke = Stroke(width = strokePx, cap = StrokeCap.Butt, join = StrokeJoin.Miter)

        when (pf.face.kind) {
            DieFaceKind.P -> {
                // SVG: M80 250 V60 H165 C245 60 245 170 165 170 H80 on 300x300
                val p = Path().apply {
                    val s0 = bilerp(quad, 80f / 300f, 250f / 300f)
                    val s1 = bilerp(quad, 80f / 300f, 60f / 300f)
                    val s2 = bilerp(quad, 165f / 300f, 60f / 300f)
                    val c1 = bilerp(quad, 245f / 300f, 60f / 300f)
                    val c2 = bilerp(quad, 245f / 300f, 170f / 300f)
                    val s3 = bilerp(quad, 165f / 300f, 170f / 300f)
                    val s4 = bilerp(quad, 80f / 300f, 170f / 300f)
                    moveTo(s0.x, s0.y)
                    lineTo(s1.x, s1.y)
                    lineTo(s2.x, s2.y)
                    cubicTo(c1.x, c1.y, c2.x, c2.y, s3.x, s3.y)
                    lineTo(s4.x, s4.y)
                }
                drawPath(p, color = Color.White, style = whiteStroke)
            }
            DieFaceKind.D -> {
                // SVG: M80 60 H135 C260 60 260 240 135 240 H80 Z on 300x300
                val d = Path().apply {
                    val s0 = bilerp(quad, 80f / 300f, 60f / 300f)
                    val s1 = bilerp(quad, 135f / 300f, 60f / 300f)
                    val c1 = bilerp(quad, 260f / 300f, 60f / 300f)
                    val c2 = bilerp(quad, 260f / 300f, 240f / 300f)
                    val s2 = bilerp(quad, 135f / 300f, 240f / 300f)
                    val s3 = bilerp(quad, 80f / 300f, 240f / 300f)
                    moveTo(s0.x, s0.y)
                    lineTo(s1.x, s1.y)
                    cubicTo(c1.x, c1.y, c2.x, c2.y, s2.x, s2.y)
                    lineTo(s3.x, s3.y)
                    close()
                }
                drawPath(d, color = Color.White, style = whiteStroke)
            }
            DieFaceKind.CROWN -> {
                // SVG: M70 220 L55 80 L112 130 L150 50 L188 130 L245 80 L230 220 Z
                val pts = listOf(
                    70f to 220f, 55f to 80f, 112f to 130f, 150f to 50f,
                    188f to 130f, 245f to 80f, 230f to 220f
                ).map { (x, y) -> bilerp(quad, x / 300f, y / 300f) }
                val crown = Path().apply {
                    moveTo(pts[0].x, pts[0].y)
                    for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                    close()
                }
                drawPath(crown, color = Color.White)
            }
            DieFaceKind.DOTS -> {
                val dotRadius = (halfSize * 0.14f).coerceAtLeast(3f)
                listOf(0.28f, 0.50f, 0.72f).forEach { u ->
                    val pt = bilerp(quad, u, 0.50f)
                    drawCircle(color = Color.White, radius = dotRadius, center = pt)
                }
            }
        }
    }
}

/**
 * Synthesizes the exact WebAudio sound sequence from `prince-developz-_splash.html`:
 * - Bounce impacts at 0.90s (vol 0.5), 1.40s (vol 0.3), 1.76s (vol 0.18):
 *   square sweep 180Hz -> 60Hz (0.14s) + click sweep 900Hz -> 300Hz (0.04s at +0.03s)
 * - Royal triangle arpeggio at 4.70s, 4.79s, 4.88s, 4.97s:
 *   523Hz, 659Hz, 784Hz, 1047Hz (0.50s each, vol 0.15)
 */
private suspend fun playPrinceDevelopzSplashAudio(cancelled: AtomicBoolean) {
    withContext(Dispatchers.Default) {
        var track: AudioTrack? = null
        try {
            val sampleRate = 22050
            val durationSec = 5.55
            val totalSamples = (sampleRate * durationSec).toInt()
            val mix = DoubleArray(totalSamples)

            fun addTone(
                startSec: Double,
                startFreq: Double,
                lenSec: Double,
                vol: Double,
                isSquare: Boolean
            ) {
                val startIdx = (startSec * sampleRate).toInt()
                val count = (lenSec * sampleRate).toInt()
                var phase = 0.0
                for (i in 0 until count) {
                    val idx = startIdx + i
                    if (idx !in 0 until totalSamples) continue
                    val u = i.toDouble() / count
                    val freq = if (isSquare) {
                        startFreq * (1.0 / 3.0).pow(u)
                    } else {
                        startFreq
                    }
                    phase += freq / sampleRate
                    val frac = phase - floor(phase)
                    val wave = if (isSquare) {
                        if (frac < 0.5) 1.0 else -1.0
                    } else {
                        // Triangle wave
                        4.0 * kotlin.math.abs(frac - 0.5) - 1.0
                    }
                    // Exponential gain ramp vol -> 0.001 over lenSec
                    val gain = vol * (0.001 / vol).coerceAtLeast(0.0001).pow(u)
                    mix[idx] += wave * gain * 0.45
                }
            }

            // Three bounce impacts
            listOf(0.90 to 0.5, 1.40 to 0.3, 1.76 to 0.18).forEach { (at, vol) ->
                addTone(at, 180.0, 0.14, vol, isSquare = true)
                addTone(at + 0.03, 900.0, 0.04, vol / 3.0, isSquare = true)
            }

            // Royal completion fanfare
            listOf(523.0, 659.0, 784.0, 1047.0).forEachIndexed { idx, freq ->
                addTone(4.70 + idx * 0.09, freq, 0.50, 0.15, isSquare = false)
            }

            val pcm = ShortArray(totalSamples) { i ->
                (mix[i].coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
            }

            if (cancelled.get()) return@withContext

            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(pcm.size * 2)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()

            var elapsed = 0L
            while (elapsed < 5550L && !cancelled.get()) {
                delay(100L)
                elapsed += 100L
            }
        } catch (_: Throwable) {
            // Safely ignore if audio hardware is unavailable
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
