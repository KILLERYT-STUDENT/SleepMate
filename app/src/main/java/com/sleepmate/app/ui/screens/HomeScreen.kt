package com.sleepmate.app.ui.screens

import android.content.Intent
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sleepmate.app.service.TimerService
import com.sleepmate.app.ui.components.AnimatedButton
import com.sleepmate.app.ui.components.TimerDisplay
import com.sleepmate.app.ui.components.TimeSelector
import com.sleepmate.app.ui.theme.DarkBg
import com.sleepmate.app.ui.theme.DarkBgSecondary
import com.sleepmate.app.ui.theme.DarkCard
import com.sleepmate.app.ui.theme.SkyBlue
import com.sleepmate.app.ui.theme.TextMuted
import com.sleepmate.app.ui.theme.TextPrimary
import com.sleepmate.app.ui.theme.TextSecondary
import com.sleepmate.app.util.PreferencesManager
import com.sleepmate.app.util.SleepAction
import kotlin.math.sin
import kotlin.random.Random

/**
 * Main home screen with:
 * - Animated starfield background
 * - Circular countdown timer display
 * - Hour/minute picker (hidden during countdown)
 * - Start/Stop gradient button
 * - Current mode indicator
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val preferencesManager = remember { PreferencesManager(context) }
    val currentAction by preferencesManager.sleepAction.collectAsState(initial = SleepAction.OFF_BOTH)

    var hours by remember { mutableIntStateOf(0) }
    var minutes by remember { mutableIntStateOf(30) }
    var isTimerRunning by remember { mutableStateOf(TimerService.isRunning) }
    var remainingMillis by remember { mutableLongStateOf(TimerService.remainingMillis) }
    var totalMillis by remember { mutableLongStateOf(TimerService.totalMillis) }

    // Sync with the foreground service
    LaunchedEffect(Unit) {
        TimerService.onTickListener = { millis ->
            remainingMillis = millis
            isTimerRunning = TimerService.isRunning
        }
        TimerService.onFinishListener = {
            isTimerRunning = false
            remainingMillis = 0
        }
        if (TimerService.isRunning) {
            isTimerRunning = true
            remainingMillis = TimerService.remainingMillis
            totalMillis = TimerService.totalMillis
        }
    }

    // ─── Starfield Background ─────────────────────────────────
    val stars = remember {
        List(50) {
            StarParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 3f + 1f,
                alpha = Random.nextFloat() * 0.5f + 0.1f,
                speed = Random.nextFloat() * 0.5f + 0.2f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val starOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "starOffset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkBg, DarkBgSecondary, DarkBg)
                )
            )
    ) {
        // Animated twinkling stars
        Canvas(modifier = Modifier.fillMaxSize()) {
            stars.forEach { star ->
                val animatedAlpha =
                    (sin((starOffset + star.speed) * Math.PI * 2).toFloat() + 1f) / 2f * star.alpha
                drawCircle(
                    color = Color.White.copy(alpha = animatedAlpha),
                    radius = star.size,
                    center = Offset(star.x * size.width, star.y * size.height)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ─── Top Bar ────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SleepMate",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = "Sweet dreams await ✨",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }

                IconButton(
                    onClick = onNavigateToSettings,
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = TextSecondary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.8f))

            // ─── Timer Ring ─────────────────────────────────────
            TimerDisplay(
                remainingMillis = if (isTimerRunning) remainingMillis else {
                    (hours * 3600L + minutes * 60L) * 1000L
                },
                totalMillis = if (isTimerRunning) totalMillis else {
                    (hours * 3600L + minutes * 60L) * 1000L
                },
                isRunning = isTimerRunning
            )

            Spacer(modifier = Modifier.height(40.dp))

            // ─── Time Picker (hidden when running) ──────────────
            if (!isTimerRunning) {
                TimeSelector(
                    hours = hours,
                    minutes = minutes,
                    onHoursChange = { hours = it },
                    onMinutesChange = { minutes = it },
                    enabled = true
                )
            }

            Spacer(modifier = Modifier.weight(0.5f))

            // ─── Mode Indicator ─────────────────────────────────
            Surface(
                color = DarkCard.copy(alpha = 0.5f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mode: ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                    Text(
                        text = currentAction.displayName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = SkyBlue
                    )
                }
            }

            // ─── Start / Stop Button ────────────────────────────
            AnimatedButton(
                text = if (isTimerRunning) "⏹  Stop Timer" else "🌙  Start Timer",
                onClick = {
                    if (isTimerRunning) {
                        val intent = Intent(context, TimerService::class.java).apply {
                            action = TimerService.ACTION_STOP
                        }
                        context.startService(intent)
                        isTimerRunning = false
                        remainingMillis = 0
                    } else {
                        val durationMillis = (hours * 3600L + minutes * 60L) * 1000L
                        if (durationMillis > 0) {
                            totalMillis = durationMillis
                            remainingMillis = durationMillis
                            val intent = Intent(context, TimerService::class.java).apply {
                                action = TimerService.ACTION_START
                                putExtra(TimerService.EXTRA_DURATION, durationMillis)
                                putExtra(TimerService.EXTRA_SLEEP_ACTION, currentAction.name)
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                context.startForegroundService(intent)
                            } else {
                                context.startService(intent)
                            }
                            isTimerRunning = true
                        }
                    }
                },
                isActive = isTimerRunning,
                enabled = isTimerRunning || (hours > 0 || minutes > 0)
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/** Data class for a background star particle. */
data class StarParticle(
    val x: Float,
    val y: Float,
    val size: Float,
    val alpha: Float,
    val speed: Float
)
