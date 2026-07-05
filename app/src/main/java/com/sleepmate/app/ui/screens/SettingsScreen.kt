package com.sleepmate.app.ui.screens

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sleepmate.app.receiver.SleepMateAdminReceiver
import com.sleepmate.app.ui.theme.DarkBg
import com.sleepmate.app.ui.theme.DarkBgSecondary
import com.sleepmate.app.ui.theme.DarkCard
import com.sleepmate.app.ui.theme.DarkSurfaceVariant
import com.sleepmate.app.ui.theme.Purple
import com.sleepmate.app.ui.theme.SkyBlue
import com.sleepmate.app.ui.theme.TextMuted
import com.sleepmate.app.ui.theme.TextPrimary
import com.sleepmate.app.ui.theme.TextSecondary
import com.sleepmate.app.util.PreferencesManager
import com.sleepmate.app.util.SleepAction
import kotlinx.coroutines.launch

/**
 * Settings screen with 3 action mode options (glassmorphism cards)
 * and an info section explaining how the app works.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val preferencesManager = remember { PreferencesManager(context) }
    val currentAction by preferencesManager.sleepAction.collectAsState(initial = SleepAction.OFF_BOTH)
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkBg, DarkBgSecondary, DarkBg)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // ─── Top Bar ────────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Choose what happens when the timer ends",
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted,
                modifier = Modifier.padding(start = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ─── Action Option Cards ────────────────────────────
            SleepAction.entries.forEach { action ->
                SettingsOptionCard(
                    action = action,
                    isSelected = currentAction == action,
                    onClick = {
                        scope.launch {
                            if (action == SleepAction.ONLY_PHONE || action == SleepAction.OFF_BOTH) {
                                requestDeviceAdmin(context)
                            }
                            preferencesManager.setSleepAction(action)
                        }
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            // ─── Info Card ──────────────────────────────────────
            Surface(
                color = DarkCard.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "ℹ️  How it works",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Music is stopped by requesting audio focus from the system\n" +
                                "• Phone screen is locked using Device Administrator\n" +
                                "• The timer runs as a background service with a notification",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ─── Option Card Component ─────────────────────────────────────

@Composable
private fun SettingsOptionCard(
    action: SleepAction,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgAlpha = if (isSelected) 0.15f else 0.05f

    val icon = when (action) {
        SleepAction.ONLY_MUSIC -> "🎵"
        SleepAction.ONLY_PHONE -> "📱"
        SleepAction.OFF_BOTH -> "🌙"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    colors = if (isSelected) {
                        listOf(
                            SkyBlue.copy(alpha = bgAlpha),
                            Purple.copy(alpha = bgAlpha)
                        )
                    } else {
                        listOf(
                            DarkCard.copy(alpha = 0.4f),
                            DarkCard.copy(alpha = 0.4f)
                        )
                    }
                )
            )
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                brush = if (isSelected) {
                    Brush.horizontalGradient(
                        colors = listOf(SkyBlue.copy(alpha = 0.6f), Purple.copy(alpha = 0.6f))
                    )
                } else {
                    Brush.horizontalGradient(
                        colors = listOf(
                            DarkSurfaceVariant.copy(alpha = 0.5f),
                            DarkSurfaceVariant.copy(alpha = 0.5f)
                        )
                    )
                },
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = icon, fontSize = 32.sp)

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = action.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = if (isSelected) TextPrimary else TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = action.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }

            // Selection radio indicator
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isSelected) {
                            Brush.horizontalGradient(listOf(SkyBlue, Purple))
                        } else {
                            Brush.horizontalGradient(
                                listOf(DarkSurfaceVariant, DarkSurfaceVariant)
                            )
                        }
                    )
                    .border(
                        width = 2.dp,
                        color = if (isSelected) Color.Transparent else TextMuted,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Text(
                        text = "✓",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ─── Helpers ────────────────────────────────────────────────────

/** Prompts the user to enable Device Administrator if not already active. */
private fun requestDeviceAdmin(context: Context) {
    val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    val adminComponent = ComponentName(context, SleepMateAdminReceiver::class.java)

    if (!dpm.isAdminActive(adminComponent)) {
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "SleepMate needs this permission to lock your phone screen when the sleep timer ends."
            )
        }
        context.startActivity(intent)
    }
}
