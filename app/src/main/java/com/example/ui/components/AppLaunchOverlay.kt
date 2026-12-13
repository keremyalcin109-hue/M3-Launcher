package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.model.IconPackStyle
import com.example.model.IconShapeStyle
import com.example.ui.LaunchingAppState
import kotlin.math.roundToInt

@Composable
fun AppLaunchOverlay(
    launchingState: LaunchingAppState,
    iconShape: IconShapeStyle,
    iconPackStyle: IconPackStyle,
    modifier: Modifier = Modifier,
) {
    val progress = remember(launchingState.timestamp) { Animatable(0f) }

    LaunchedEffect(launchingState.timestamp) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 270,
                easing = FastOutSlowInEasing,
            ),
        )
    }

    val p = progress.value.coerceIn(0f, 1f)
    val density = LocalDensity.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f || isSystemInDarkTheme()
    val app = launchingState.app

    val startContainerColor: Color
    val startContentColor: Color
    when (iconPackStyle) {
        IconPackStyle.M3_EXPRESSIVE -> {
            val tonal = remember(app.packageName, app.label) { resolveM3ExpressiveTonalPair(app) }
            startContainerColor = tonal.container(isDark)
            startContentColor = tonal.onContainer(isDark)
        }
        IconPackStyle.MATERIAL_YOU -> {
            startContainerColor = MaterialTheme.colorScheme.primaryContainer
            startContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        }
        IconPackStyle.SYSTEM -> {
            startContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            startContentColor = MaterialTheme.colorScheme.onSurface
        }
    }

    val colorBlend = ((p - 0.35f) / 0.60f).coerceIn(0f, 1f)
    val morphedContainerColor = lerpColor(
        startContainerColor,
        MaterialTheme.colorScheme.surface,
        colorBlend,
    )

    val monochromeFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.18f) })
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("app_launch_overlay"),
    ) {
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }
        val fallbackSizePx = with(density) { 56.dp.toPx() }

        val bounds = launchingState.sourceBounds
        val startWidthPx = bounds?.width?.takeIf { it > 4f } ?: fallbackSizePx
        val startHeightPx = bounds?.height?.takeIf { it > 4f } ?: fallbackSizePx
        val startLeftPx = bounds?.left ?: ((maxWidthPx - startWidthPx) / 2f)
        val startTopPx = bounds?.top ?: ((maxHeightPx - startHeightPx) / 2f)

        val startCornerPx = with(density) {
            when (iconShape) {
                IconShapeStyle.CIRCLE -> startWidthPx / 2f
                IconShapeStyle.SQUIRCLE -> 18.dp.toPx()
                IconShapeStyle.ROUNDED_SQUARE -> 12.dp.toPx()
                IconShapeStyle.PEBBLE -> 22.dp.toPx()
                IconShapeStyle.TEARDROP -> 24.dp.toPx()
            }
        }

        val currentLeftPx = lerp(startLeftPx, 0f, p)
        val currentTopPx = lerp(startTopPx, 0f, p)
        val currentWidthPx = lerp(startWidthPx, maxWidthPx, p)
        val currentHeightPx = lerp(startHeightPx, maxHeightPx, p)
        val currentCornerPx = lerp(startCornerPx, 0f, p)

        val currentWidthDp = with(density) { currentWidthPx.toDp() }
        val currentHeightDp = with(density) { currentHeightPx.toDp() }
        val startIconDp = with(density) { startWidthPx.toDp() }

        // Dim home workspace underneath as the launched app container lifts forward
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.28f * p)),
        )

        val iconScale = lerp(1f, 1.55f, p)
        val iconAlpha = if (p < 0.72f) 1f else lerp(1f, 0.35f, (p - 0.72f) / 0.28f)

        Surface(
            modifier = Modifier
                .offset { IntOffset(currentLeftPx.roundToInt(), currentTopPx.roundToInt()) }
                .size(width = currentWidthDp, height = currentHeightDp),
            shape = RoundedCornerShape(with(density) { currentCornerPx.toDp() }),
            color = morphedContainerColor,
            tonalElevation = lerp(4f, 0f, p).dp,
            shadowElevation = lerp(8f, 0f, p).dp,
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(startIconDp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                            alpha = iconAlpha
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    val glyph = app.glyphBitmap
                    when {
                        iconPackStyle == IconPackStyle.M3_EXPRESSIVE && glyph != null -> {
                            Image(
                                bitmap = glyph,
                                contentDescription = app.label,
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(startContentColor),
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        iconPackStyle == IconPackStyle.M3_EXPRESSIVE && app.iconBitmap != null -> {
                            Image(
                                bitmap = app.iconBitmap,
                                contentDescription = app.label,
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(startContentColor),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(startIconDp * 0.16f),
                            )
                        }
                        iconPackStyle == IconPackStyle.MATERIAL_YOU && glyph != null -> {
                            Image(
                                bitmap = glyph,
                                contentDescription = app.label,
                                contentScale = ContentScale.Fit,
                                colorFilter = ColorFilter.tint(startContentColor),
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        app.iconBitmap != null -> {
                            Image(
                                bitmap = app.iconBitmap,
                                contentDescription = app.label,
                                contentScale = ContentScale.Crop,
                                colorFilter = if (iconPackStyle == IconPackStyle.MATERIAL_YOU) {
                                    monochromeFilter
                                } else {
                                    null
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(if (iconPackStyle == IconPackStyle.MATERIAL_YOU) 8.dp else 0.dp)
                                    .clip(iconShapeForStyle(iconShape)),
                            )
                        }
                        app.label.isNotBlank() -> {
                            Text(
                                text = app.label.first().uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = startContentColor,
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = app.label,
                                tint = startContentColor,
                                modifier = Modifier.size(startIconDp * 0.48f),
                            )
                        }
                    }
                }
            }
        }
    }
}
