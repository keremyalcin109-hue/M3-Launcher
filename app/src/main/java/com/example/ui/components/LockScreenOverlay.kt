package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DeviceTelemetry
import com.example.model.LockClockStyle
import com.example.model.NetworkStatus
import com.example.model.WallpaperOption
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LockScreenOverlay(
    currentTimeMillis: Long,
    telemetry: DeviceTelemetry,
    customNote: String,
    clockStyle: LockClockStyle,
    wallpaperOption: WallpaperOption,
    customWallpaperUri: String?,
    hasPinSet: Boolean,
    isPinPadVisible: Boolean,
    pinError: Boolean,
    isFlashlightOn: Boolean,
    snackbarHostState: SnackbarHostState,
    onRequestUnlock: () -> Unit,
    onDismissPinPad: () -> Unit,
    onSubmitPin: (String) -> Unit,
    onClearPinError: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onLaunchCamera: () -> Unit,
    modifier: Modifier = Modifier,
    wallpaperDimPercent: Int = 25,
    use24HourClock: Boolean = true,
    showStatusChips: Boolean = true,
) {
    val haptics = LocalHapticFeedback.current
    val trLocale = remember { Locale("tr", "TR") }
    val dateText = remember(currentTimeMillis) {
        SimpleDateFormat("d MMMM, EEEE", trLocale).format(Date(currentTimeMillis))
    }
    val timePattern = if (use24HourClock) "HH:mm" else "hh:mm a"
    val hourPattern = if (use24HourClock) "HH" else "hh"
    val timeText = remember(currentTimeMillis, timePattern) {
        SimpleDateFormat(timePattern, trLocale).format(Date(currentTimeMillis))
    }
    val hourText = remember(currentTimeMillis, hourPattern) {
        SimpleDateFormat(hourPattern, trLocale).format(Date(currentTimeMillis))
    }
    val minuteText = remember(currentTimeMillis) {
        SimpleDateFormat("mm", trLocale).format(Date(currentTimeMillis))
    }

    // Consume system Back on lock screen; dismiss PIN pad back to main lock view if open
    BackHandler(enabled = true) {
        if (isPinPadVisible) {
            onDismissPinPad()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("lock_screen_overlay"),
    ) {
        WallpaperBackground(
            wallpaperOption = wallpaperOption,
            customWallpaperUri = customWallpaperUri,
            dimPercent = wallpaperDimPercent,
        )

        // Soft contrast scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.24f)),
        )

        // Main Lock Screen View with interactive swipe-up drag physics
        AnimatedVisibility(
            visible = !isPinPadVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            val scope = rememberCoroutineScope()
            val dragOffsetY = remember { Animatable(0f) }
            val unlockTransition = rememberInfiniteTransition(label = "lock_unlock_pulse")
            val unlockPulse by unlockTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.06f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1800, easing = EaseInOutSine),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "unlock_circle_pulse",
            )
            val hintBobY by unlockTransition.animateFloat(
                initialValue = 2f,
                targetValue = -3f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1400, easing = EaseInOutSine),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "unlock_hint_bob",
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val clamped = dragOffsetY.value.coerceAtMost(0f)
                        translationY = clamped * 0.55f
                        alpha = (1f + clamped / 520f).coerceIn(0.45f, 1f)
                    }
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { _, dragAmount ->
                                scope.launch {
                                    val next = (dragOffsetY.value + dragAmount).coerceIn(-360f, 40f)
                                    dragOffsetY.snapTo(next)
                                }
                            },
                            onDragEnd = {
                                scope.launch {
                                    if (dragOffsetY.value < -120f) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onRequestUnlock()
                                    }
                                    dragOffsetY.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium,
                                        ),
                                    )
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    dragOffsetY.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                }
                            },
                        )
                    }
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 560.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Top status badge: Lock status + network
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                        tonalElevation = 2.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = stringResource(R.string.lock_screen_cd),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Icon(
                                imageVector = when (telemetry.networkStatus) {
                                    NetworkStatus.WIFI -> Icons.Rounded.Wifi
                                    NetworkStatus.CELLULAR -> Icons.Rounded.SignalCellularAlt
                                    NetworkStatus.OFFLINE -> Icons.Rounded.WifiOff
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Pixel 27 Clock Styles
                    LockScreenClockSection(
                        clockStyle = clockStyle,
                        hourText = hourText,
                        minuteText = minuteText,
                        timeText = timeText,
                        dateText = dateText,
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // At-a-Glance Lock Pills (Battery + Custom Note)
                    if (showStatusChips) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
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

                            if (customNote.isNotBlank()) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f),
                                    tonalElevation = 3.dp,
                                    modifier = Modifier.widthIn(max = 220.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WbSunny,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = customNote,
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

                    Spacer(modifier = Modifier.weight(1f))
                }

                // Bottom Controls: Flashlight • Unlock/Fingerprint • Camera
                Row(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LockShortcutButton(
                        icon = if (isFlashlightOn) {
                            Icons.Rounded.FlashlightOn
                        } else {
                            Icons.Rounded.FlashlightOff
                        },
                        contentDescription = stringResource(R.string.lock_flashlight_cd),
                        active = isFlashlightOn,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleFlashlight()
                        },
                        testTag = "lock_flashlight_button",
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.large)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onRequestUnlock()
                            }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag("lock_unlock_button"),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
                            tonalElevation = 6.dp,
                            modifier = Modifier
                                .size(64.dp)
                                .graphicsLayer {
                                    scaleX = unlockPulse
                                    scaleY = unlockPulse
                                }
                                .minimumInteractiveComponentSize(),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (hasPinSet) {
                                        Icons.Rounded.Fingerprint
                                    } else {
                                        Icons.Rounded.LockOpen
                                    },
                                    contentDescription = stringResource(R.string.lock_unlock_cd),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .size(16.dp)
                                    .graphicsLayer { translationY = hintBobY * density },
                            )
                            Text(
                                text = stringResource(R.string.lock_swipe_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    LockShortcutButton(
                        icon = Icons.Rounded.PhotoCamera,
                        contentDescription = stringResource(R.string.lock_camera_cd),
                        active = false,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onLaunchCamera()
                        },
                        testTag = "lock_camera_button",
                    )
                }
            }
        }

        // M3 Expressive PIN Pad View
        AnimatedVisibility(
            visible = isPinPadVisible,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
            modifier = Modifier.fillMaxSize(),
        ) {
            LockPinPadOverlay(
                timeText = timeText,
                pinError = pinError,
                onDismiss = onDismissPinPad,
                onSubmitPin = onSubmitPin,
                onClearPinError = onClearPinError,
            )
        }

        // Snackbar Host so flashlight/camera errors surface cleanly on lock screen
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 96.dp, start = 16.dp, end = 16.dp),
        )
    }
}

@Composable
private fun LockScreenClockSection(
    clockStyle: LockClockStyle,
    hourText: String,
    minuteText: String,
    timeText: String,
    dateText: String,
) {
    val clockShadow = Shadow(
        color = Color.Black.copy(alpha = 0.45f),
        offset = Offset(0f, 4f),
        blurRadius = 12f,
    )

    AnimatedContent(
        targetState = clockStyle,
        transitionSpec = {
            (fadeIn(tween(300)) + scaleIn(initialScale = 0.94f)) togetherWith
                (fadeOut(tween(200)) + scaleOut(targetScale = 0.96f))
        },
        label = "lock_clock_style_switch",
    ) { activeStyle ->
        when (activeStyle) {
        LockClockStyle.STACKED -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.testTag("lock_clock_stacked"),
            ) {
                Text(
                    text = hourText,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 92.sp,
                    lineHeight = 84.sp,
                    letterSpacing = (-3).sp,
                    color = Color.White,
                    style = MaterialTheme.typography.displayLarge.copy(shadow = clockShadow),
                )
                Text(
                    text = minuteText,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 92.sp,
                    lineHeight = 84.sp,
                    letterSpacing = (-3).sp,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    style = MaterialTheme.typography.displayLarge.copy(shadow = clockShadow),
                )
            }
        }

        LockClockStyle.CLASSIC -> {
            Text(
                text = timeText,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 72.sp,
                lineHeight = 76.sp,
                letterSpacing = (-2).sp,
                color = Color.White,
                style = MaterialTheme.typography.displayLarge.copy(shadow = clockShadow),
                modifier = Modifier.testTag("lock_clock_classic"),
            )
        }

        LockClockStyle.PILL -> {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
                tonalElevation = 6.dp,
                modifier = Modifier.testTag("lock_clock_pill"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = timeText,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 42.sp,
                        letterSpacing = (-1).sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Column {
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.onboarding_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun LockShortcutButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val containerColor by animateColorAsState(
        targetValue = if (active) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f)
        },
        label = "lock_shortcut_container",
    )
    val contentColor by animateColorAsState(
        targetValue = if (active) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        label = "lock_shortcut_content",
    )

    Surface(
        shape = CircleShape,
        color = containerColor,
        tonalElevation = 4.dp,
        modifier = Modifier
            .size(54.dp)
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun LockPinPadOverlay(
    timeText: String,
    pinError: Boolean,
    onDismiss: () -> Unit,
    onSubmitPin: (String) -> Unit,
    onClearPinError: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var enteredPin by remember { mutableStateOf("") }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(pinError) {
        if (pinError) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            listOf(-22f, 22f, -16f, 16f, -9f, 9f, 0f).forEach { target ->
                shakeOffset.animateTo(
                    targetValue = target,
                    animationSpec = tween(durationMillis = 48),
                )
            }
            delay(140L)
            enteredPin = ""
        }
    }

    fun appendDigit(digit: String) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (pinError) {
            onClearPinError()
            enteredPin = digit
            return
        }
        if (enteredPin.length < 4) {
            val next = enteredPin + digit
            enteredPin = next
            if (next.length == 4) {
                onSubmitPin(next)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .testTag("lock_pin_pad"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Compact time + lock badge
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Text(
                text = if (pinError) {
                    stringResource(R.string.lock_pin_wrong)
                } else {
                    stringResource(R.string.lock_pin_prompt)
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (pinError) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center,
            )

            // 4 Animated PIN dots with error shake
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.graphicsLayer { translationX = shakeOffset.value },
            ) {
                repeat(4) { index ->
                    val filled = index < enteredPin.length
                    val dotSize by animateDpAsState(
                        targetValue = if (filled) 18.dp else 14.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "pin_dot_size_$index",
                    )
                    val dotColor by animateColorAsState(
                        targetValue = when {
                            pinError -> MaterialTheme.colorScheme.error
                            filled -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        label = "pin_dot_color_$index",
                    )
                    Surface(
                        shape = CircleShape,
                        color = dotColor,
                        modifier = Modifier.size(dotSize),
                    ) {}
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 3x4 M3 Expressive Keypad
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
            )
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                rows.forEach { rowDigits ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        rowDigits.forEach { digit ->
                            PinDigitKey(
                                digit = digit,
                                onClick = { appendDigit(digit) },
                            )
                        }
                    }
                }

                // Bottom row: Cancel, 0, Backspace
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    PinActionKey(
                        icon = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_cancel),
                        onClick = onDismiss,
                        testTag = "pin_cancel_button",
                    )
                    PinDigitKey(
                        digit = "0",
                        onClick = { appendDigit("0") },
                    )
                    PinActionKey(
                        icon = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = stringResource(R.string.lock_backspace_cd),
                        onClick = {
                            if (pinError) onClearPinError()
                            if (enteredPin.isNotEmpty()) {
                                enteredPin = enteredPin.dropLast(1)
                            }
                        },
                        testTag = "pin_backspace_button",
                    )
                }
            }
        }
    }
}

@Composable
private fun PinDigitKey(
    digit: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "pin_digit_scale_$digit",
    )

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 3.dp,
        modifier = Modifier
            .size(72.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .testTag("pin_key_$digit"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun PinActionKey(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "pin_action_scale_$testTag",
    )

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        tonalElevation = 2.dp,
        modifier = Modifier
            .size(72.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
