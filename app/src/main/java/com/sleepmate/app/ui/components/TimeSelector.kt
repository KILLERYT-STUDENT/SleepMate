package com.sleepmate.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sleepmate.app.ui.theme.DarkCard
import com.sleepmate.app.ui.theme.DarkSurfaceVariant
import com.sleepmate.app.ui.theme.Purple
import com.sleepmate.app.ui.theme.SkyBlue
import com.sleepmate.app.ui.theme.TextMuted
import com.sleepmate.app.ui.theme.TextPrimary
import com.sleepmate.app.ui.theme.TextSecondary

/**
 * Time picker with up/down buttons for hours (0-3) and minutes (0-59).
 * Automatically caps minutes to 0 when hours is set to 3 (max 3h).
 */
@Composable
fun TimeSelector(
    hours: Int,
    minutes: Int,
    onHoursChange: (Int) -> Unit,
    onMinutesChange: (Int) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NumberPicker(
            value = hours,
            range = 0..3,
            step = 1,
            onValueChange = { newHours ->
                onHoursChange(newHours)
                if (newHours == 3) onMinutesChange(0)
            },
            label = "hr",
            enabled = enabled
        )

        Text(
            text = ":",
            style = MaterialTheme.typography.headlineLarge,
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        NumberPicker(
            value = minutes,
            range = 0..59,
            step = 5,
            onValueChange = onMinutesChange,
            label = "min",
            enabled = enabled && hours < 3
        )
    }
}

@Composable
private fun NumberPicker(
    value: Int,
    range: IntRange,
    step: Int = 1,
    onValueChange: (Int) -> Unit,
    label: String,
    enabled: Boolean = true
) {
    val alpha = if (enabled) 1f else 0.4f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DarkCard.copy(alpha = 0.6f),
                        DarkSurfaceVariant.copy(alpha = 0.3f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SkyBlue.copy(alpha = 0.2f),
                        Purple.copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Up button
        IconButton(
            onClick = {
                val next = value + step
                if (next <= range.last) onValueChange(next)
            },
            enabled = enabled && value + step <= range.last
        ) {
            Text(
                text = "▲",
                color = SkyBlue.copy(alpha = alpha),
                fontSize = 20.sp
            )
        }

        // Current value
        Text(
            text = String.format("%02d", value),
            style = MaterialTheme.typography.displayMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp
            ),
            color = TextPrimary.copy(alpha = alpha)
        )

        // Unit label
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted.copy(alpha = alpha)
        )

        // Down button
        IconButton(
            onClick = {
                val next = value - step
                if (next >= range.first) onValueChange(next)
            },
            enabled = enabled && value - step >= range.first
        ) {
            Text(
                text = "▼",
                color = SkyBlue.copy(alpha = alpha),
                fontSize = 20.sp
            )
        }
    }
}
