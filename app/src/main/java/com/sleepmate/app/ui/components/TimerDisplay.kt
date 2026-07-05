package com.sleepmate.app.ui.components

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sleepmate.app.ui.theme.DarkSurfaceVariant
import com.sleepmate.app.ui.theme.Purple
import com.sleepmate.app.ui.theme.SkyBlue
import com.sleepmate.app.ui.theme.TextMuted
import com.sleepmate.app.ui.theme.TextPrimary

/**
 * Circular animated timer display with gradient progress ring,
 * glow effects, and orbiting particles.
 */
@Composable
fun TimerDisplay(
    remainingMillis: Long,
    totalMillis: Long,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    val progress = if (totalMillis > 0) remainingMillis.toFloat() / totalMillis.toFloat() else 1f

    // ─── Animations ──────────────────────────────────────────
    val infiniteTransition = rememberInfiniteTransition(label = "glow")

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(500, easing = EaseInOutCubic),
        label = "progress"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(280.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 12.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2
            val center = Offset(size.width / 2, size.height / 2)
            val topLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2, radius * 2)

            // Background track ring
            drawArc(
                color = DarkSurfaceVariant,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Outer glow when running
            if (isRunning) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SkyBlue.copy(alpha = glowAlpha * 0.15f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius + 40.dp.toPx()
                    )
                )
            }

            // Gradient progress arc
            if (animatedProgress > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(SkyBlue, Purple, SkyBlue),
                        center = center
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Glowing dot at the progress endpoint
                if (isRunning) {
                    val angle = Math.toRadians((-90.0 + 360.0 * animatedProgress))
                    val endX = center.x + radius * Math.cos(angle).toFloat()
                    val endY = center.y + radius * Math.sin(angle).toFloat()
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Purple.copy(alpha = glowAlpha),
                                Color.Transparent
                            ),
                            center = Offset(endX, endY),
                            radius = 20.dp.toPx()
                        )
                    )
                }
            }

            // Orbiting decorative particles
            if (isRunning) {
                rotate(rotation, pivot = center) {
                    for (i in 0..5) {
                        val particleAngle = Math.toRadians((i * 60.0))
                        val particleRadius = radius + 24.dp.toPx()
                        val px = center.x + particleRadius * Math.cos(particleAngle).toFloat()
                        val py = center.y + particleRadius * Math.sin(particleAngle).toFloat()
                        drawCircle(
                            color = if (i % 2 == 0) SkyBlue.copy(alpha = 0.4f)
                            else Purple.copy(alpha = 0.4f),
                            radius = 2.dp.toPx(),
                            center = Offset(px, py)
                        )
                    }
                }
            }
        }

        // ─── Countdown Text ─────────────────────────────────────
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatTime(remainingMillis),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Light,
                    fontSize = 48.sp,
                    letterSpacing = 2.sp
                ),
                color = TextPrimary
            )
            if (isRunning) {
                Text(
                    text = "remaining",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
        }
    }
}

private fun formatTime(millis: Long): String {
    val totalSeconds = millis / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}
