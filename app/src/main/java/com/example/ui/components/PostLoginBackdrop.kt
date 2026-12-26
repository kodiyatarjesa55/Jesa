package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.theme.AbyssBlack
import com.example.ui.theme.ElectricBlue400
import com.example.ui.theme.ElectricBlue500
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.Navy900
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Unique futuristic luxury post-login backdrop shown immediately after successful login.
 * Layers matte black (#080B12), midnight navy (#101B35) gradients, brushed titanium texture,
 * and subtle real-time animated 3D abstract gym-inspired rings (machined barbell plate arcs),
 * perspective floor grid lines, breathing electric-blue neon orbs, and a lazy diagonal shimmer.
 */
@Composable
fun PostLoginAnimatedBackdrop(
    accentColor: Color = ElectricBlue500,
    ambientGlowEnabled: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    val texturePainter = if (isInspection) painterResource(R.drawable.img_ambient_mesh) else null
    val meshRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.img_ambient_mesh)
            .allowHardware(false)
            .crossfade(true)
            .build()
    }

    val transition = rememberInfiniteTransition(label = "post_login_atmosphere")
    val slowAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 48000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotation"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val sweepPhase by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "light_sweep"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF0E1B38),
                        0.28f to Navy900.copy(alpha = 0.88f),
                        0.64f to MatteBlack,
                        1.0f to AbyssBlack
                    )
                )
            )
    ) {
        // Brushed dark titanium texture under-layer
        AsyncImage(
            model = meshRequest,
            contentDescription = null,
            placeholder = texturePainter,
            error = texturePainter,
            contentScale = ContentScale.Crop,
            alpha = if (ambientGlowEnabled) 0.42f else 0.22f,
            modifier = Modifier.fillMaxSize()
        )

        // Real-time animated 3D abstract gym geometry & ambient electric-blue lighting
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // Readability matte veil keeping exact #080B12 deep contrast
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to MatteBlack.copy(alpha = 0.42f),
                        0.45f to MatteBlack.copy(alpha = 0.58f),
                        0.85f to MatteBlack.copy(alpha = 0.78f),
                        1.0f to MatteBlack.copy(alpha = 0.90f)
                    )
                )
            )

            if (ambientGlowEnabled) {
                val breathe = 0.88f + (glowPulse * 0.24f)

                // Breathing electric-blue neon halo (upper right)
                val upperRadius = (w * 0.88f * breathe).coerceAtLeast(1f)
                val upperCenter = Offset(w * 0.86f, h * 0.10f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.26f),
                            ElectricBlue400.copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        center = upperCenter,
                        radius = upperRadius
                    ),
                    radius = upperRadius,
                    center = upperCenter
                )

                // Counter-balanced deep cyan-navy orb (mid-lower left)
                val lowerRadius = (w * 0.72f * (1.12f - glowPulse * 0.16f)).coerceAtLeast(1f)
                val lowerCenter = Offset(w * 0.08f, h * 0.76f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ElectricBlue500.copy(alpha = 0.16f),
                            Navy900.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = lowerCenter,
                        radius = lowerRadius
                    ),
                    radius = lowerRadius,
                    center = lowerCenter
                )

                // Subtle 3D architectural perspective floor grid at bottom edge
                val horizonY = h * 0.74f
                val gridLineColor = ElectricBlue400.copy(alpha = 0.065f)
                val vanishX = w * 0.5f
                for (i in -5..5) {
                    val bottomX = vanishX + (i * w * 0.22f)
                    drawLine(
                        color = gridLineColor,
                        start = Offset(vanishX + i * w * 0.04f, horizonY),
                        end = Offset(bottomX, h),
                        strokeWidth = 1f
                    )
                }
                for (row in 1..4) {
                    val t = (row / 4f)
                    val y = horizonY + (h - horizonY) * (t * t)
                    drawLine(
                        color = ElectricBlue500.copy(alpha = 0.04f + t * 0.04f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 0.9f
                    )
                }

                // Abstract machined barbell-plate concentric rings (opposing ultra-slow rotation)
                val ringCenter = Offset(w * 0.88f, h * 0.20f)
                val outerR = (w * 0.54f).coerceAtLeast(40f)
                val midR = outerR * 0.76f
                val innerR = outerR * 0.52f

                // Outer precision ring arcs
                rotate(degrees = slowAngle, pivot = ringCenter) {
                    val outerRectTopLeft = Offset(ringCenter.x - outerR, ringCenter.y - outerR)
                    val outerSize = Size(outerR * 2f, outerR * 2f)
                    for (seg in 0 until 4) {
                        drawArc(
                            color = ElectricBlue400.copy(alpha = if (seg % 2 == 0) 0.16f else 0.08f),
                            startAngle = seg * 90f + 10f,
                            sweepAngle = 56f,
                            useCenter = false,
                            topLeft = outerRectTopLeft,
                            size = outerSize,
                            style = Stroke(width = 2.0f, cap = StrokeCap.Round)
                        )
                    }
                    // Precision calibration ticks evoking machined iron gym plates
                    for (tick in 0 until 24) {
                        val rad = (tick * 15.0) * PI / 180.0
                        val tInner = outerR * 0.90f
                        val tOuter = if (tick % 6 == 0) outerR * 0.98f else outerR * 0.94f
                        drawLine(
                            color = ElectricBlue400.copy(alpha = if (tick % 6 == 0) 0.20f else 0.08f),
                            start = Offset(
                                ringCenter.x + (cos(rad) * tInner).toFloat(),
                                ringCenter.y + (sin(rad) * tInner).toFloat()
                            ),
                            end = Offset(
                                ringCenter.x + (cos(rad) * tOuter).toFloat(),
                                ringCenter.y + (sin(rad) * tOuter).toFloat()
                            ),
                            strokeWidth = if (tick % 6 == 0) 1.6f else 0.9f
                        )
                    }
                }

                // Counter-rotating mid metallic bevel ring
                rotate(degrees = -slowAngle * 0.7f, pivot = ringCenter) {
                    val midRectTopLeft = Offset(ringCenter.x - midR, ringCenter.y - midR)
                    val midSize = Size(midR * 2f, midR * 2f)
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                ElectricBlue400.copy(alpha = 0.22f),
                                accentColor.copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            center = ringCenter
                        ),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = midRectTopLeft,
                        size = midSize,
                        style = Stroke(width = 3.0f, cap = StrokeCap.Round)
                    )
                }

                // Inner subtle core circle
                drawCircle(
                    color = accentColor.copy(alpha = 0.10f),
                    radius = innerR,
                    center = ringCenter,
                    style = Stroke(width = 1.2f)
                )

                // Soft diagonal specular light beam gliding smoothly across dark metal
                val sweepX = w * sweepPhase
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            ElectricBlue400.copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        start = Offset(sweepX - w * 0.28f, 0f),
                        end = Offset(sweepX + w * 0.16f, h)
                    ),
                    start = Offset(sweepX - w * 0.28f, 0f),
                    end = Offset(sweepX + w * 0.16f, h),
                    strokeWidth = w * 0.22f
                )
            }
        }

        content()
    }
}
