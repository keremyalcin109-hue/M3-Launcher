package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AppInfo
import com.example.model.IconPackStyle
import com.example.model.IconShapeStyle
import com.example.model.IconSizePreset

fun iconShapeForStyle(style: IconShapeStyle): Shape = when (style) {
    IconShapeStyle.CIRCLE -> CircleShape
    IconShapeStyle.SQUIRCLE -> RoundedCornerShape(18.dp)
    IconShapeStyle.ROUNDED_SQUARE -> RoundedCornerShape(12.dp)
    IconShapeStyle.PEBBLE -> RoundedCornerShape(
        topStart = 24.dp,
        topEnd = 14.dp,
        bottomStart = 16.dp,
        bottomEnd = 24.dp,
    )
    IconShapeStyle.TEARDROP -> RoundedCornerShape(
        topStart = 28.dp,
        topEnd = 28.dp,
        bottomStart = 28.dp,
        bottomEnd = 8.dp,
    )
}

fun iconDpForPreset(preset: IconSizePreset, baseDp: Dp): Dp = when (preset) {
    IconSizePreset.COMPACT -> (baseDp - 6.dp).coerceAtLeast(42.dp)
    IconSizePreset.MEDIUM -> baseDp
    IconSizePreset.LARGE -> baseDp + 6.dp
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherAppItem(
    app: AppInfo,
    iconShape: IconShapeStyle,
    iconPackStyle: IconPackStyle,
    showLabel: Boolean,
    onLightWallpaperScrim: Boolean,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 56.dp,
    testTagPrefix: String = "app_item",
    onBoundsClick: ((Rect?) -> Unit)? = null,
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var iconBounds by remember { mutableStateOf<Rect?>(null) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "app_icon_press_scale",
    )

    val shape = remember(iconShape) { iconShapeForStyle(iconShape) }
    val labelColor = if (onLightWallpaperScrim) Color.White else MaterialTheme.colorScheme.onSurface
    val monochromeFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.18f) })
    }
    val isMaterialYou = iconPackStyle == IconPackStyle.MATERIAL_YOU

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .scale(scale)
            .clip(MaterialTheme.shapes.small)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = {
                    onBoundsClick?.invoke(iconBounds)
                    onClick()
                },
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            )
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag("${testTagPrefix}_${app.packageName}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (iconPackStyle == IconPackStyle.M3_EXPRESSIVE) {
            M3ExpressiveIconSurface(
                app = app,
                shape = shape,
                iconSize = iconSize,
                modifier = Modifier.onGloballyPositioned { coords ->
                    if (coords.isAttached) {
                        iconBounds = coords.boundsInRoot()
                    }
                },
            )
        } else {
            Surface(
                modifier = Modifier
                    .size(iconSize)
                    .onGloballyPositioned { coords ->
                        if (coords.isAttached) {
                            iconBounds = coords.boundsInRoot()
                        }
                    },
                shape = shape,
                color = if (isMaterialYou) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f)
                },
                tonalElevation = if (isMaterialYou) 3.dp else 1.dp,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    val glyph = app.glyphBitmap
                    if (isMaterialYou && glyph != null) {
                        Image(
                            bitmap = glyph,
                            contentDescription = app.label,
                            contentScale = ContentScale.Fit,
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimaryContainer),
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else if (app.iconBitmap != null) {
                        Image(
                            bitmap = app.iconBitmap,
                            contentDescription = app.label,
                            contentScale = ContentScale.Crop,
                            colorFilter = if (isMaterialYou) monochromeFilter else null,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (isMaterialYou) 8.dp else 0.dp)
                                .clip(shape),
                        )
                        if (isMaterialYou) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = app.label,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(iconSize * 0.52f),
                        )
                    }
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Medium,
                    shadow = if (onLightWallpaperScrim) {
                        Shadow(
                            color = Color.Black.copy(alpha = 0.65f),
                            offset = Offset(0f, 2f),
                            blurRadius = 6f,
                        )
                    } else {
                        null
                    },
                ),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 76.dp),
            )
        }
    }
}
