package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DeviceTelemetry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun AtAGlanceWidget(
    currentTimeMillis: Long,
    telemetry: DeviceTelemetry,
    customNote: String,
    onClockClick: () -> Unit,
    onDateClick: () -> Unit,
    onNoteClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLockClick: () -> Unit,
    modifier: Modifier = Modifier,
    showGreeting: Boolean = true,
    use24HourClock: Boolean = true,
) {
    val trLocale = remember { Locale("tr", "TR") }
    val dateText = remember(currentTimeMillis) {
        SimpleDateFormat("d MMMM, EEEE", trLocale).format(Date(currentTimeMillis))
    }
    val timePattern = if (use24HourClock) "HH:mm" else "hh:mm a"
    val timeText = remember(currentTimeMillis, timePattern) {
        SimpleDateFormat(timePattern, trLocale).format(Date(currentTimeMillis))
    }
    val greetingRes = remember(currentTimeMillis) {
        val hour = Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
            .get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> R.string.at_a_glance_greeting_morning
            in 12..17 -> R.string.at_a_glance_greeting_afternoon
            in 18..21 -> R.string.at_a_glance_greeting_evening
            else -> R.string.at_a_glance_greeting_night
        }
    }

    val textShadow = Shadow(
        color = Color.Black.copy(alpha = 0.5f),
        offset = Offset(0f, 3f),
        blurRadius = 8f,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                AnimatedVisibility(
                    visible = showGreeting,
                    enter = fadeIn() + slideInVertically { -it / 2 },
                    exit = fadeOut() + slideOutVertically { -it / 2 },
                ) {
                    Column {
                        Text(
                            text = stringResource(greetingRes),
                            style = MaterialTheme.typography.labelLarge.copy(shadow = textShadow),
                            color = Color.White.copy(alpha = 0.88f),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        shadow = textShadow,
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.small)
                        .clickable(onClick = onDateClick)
                        .padding(vertical = 2.dp)
                        .testTag("at_a_glance_date"),
                )
                Spacer(modifier = Modifier.height(4.dp))
                AnimatedContent(
                    targetState = timeText,
                    transitionSpec = {
                        (fadeIn() + slideInVertically { it / 4 }) togetherWith
                            (fadeOut() + slideOutVertically { -it / 4 })
                    },
                    label = "home_clock_tick",
                ) { animatedTime ->
                    Text(
                        text = animatedTime,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            shadow = textShadow,
                        ),
                        color = Color.White,
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .clickable(onClick = onClockClick)
                            .testTag("at_a_glance_clock"),
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onLockClick,
                    modifier = Modifier.testTag("home_lock_button"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                        tonalElevation = 4.dp,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = stringResource(R.string.lock_screen_cd),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp).size(20.dp),
                        )
                    }
                }

                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.testTag("home_settings_button"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                        tonalElevation = 4.dp,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.settings_cd),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp).size(20.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Battery pill
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.76f),
                tonalElevation = 3.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (telemetry.isCharging) {
                            Icons.Rounded.BatteryChargingFull
                        } else {
                            Icons.Rounded.BatteryStd
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (telemetry.isCharging) {
                            stringResource(R.string.at_a_glance_charging, telemetry.batteryPercent)
                        } else {
                            stringResource(R.string.at_a_glance_battery, telemetry.batteryPercent)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Custom At a Glance note / reminder chip
            val noteInteraction = remember { MutableInteractionSource() }
            val notePressed by noteInteraction.collectIsPressedAsState()
            val noteScale by animateFloatAsState(
                targetValue = if (notePressed) 0.94f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "note_chip_scale",
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                tonalElevation = 3.dp,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .graphicsLayer {
                        scaleX = noteScale
                        scaleY = noteScale
                    }
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = noteInteraction,
                        indication = null,
                        onClick = onNoteClick,
                    )
                    .testTag("at_a_glance_note_chip"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (customNote.isNotBlank()) Icons.Rounded.WbSunny else Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = customNote.ifBlank { stringResource(R.string.at_a_glance_add_note) },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
