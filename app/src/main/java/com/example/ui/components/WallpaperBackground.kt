package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.model.WallpaperOption

@Composable
fun WallpaperBackground(
    wallpaperOption: WallpaperOption,
    customWallpaperUri: String?,
    modifier: Modifier = Modifier,
    dimPercent: Int = 25,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val surface = MaterialTheme.colorScheme.surface
    val dimAlpha = (dimPercent / 100f).coerceIn(0f, 0.72f)

    val infiniteTransition = rememberInfiniteTransition(label = "wallpaper_ambient")
    val driftPrimary by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "wallpaper_drift_primary",
    )
    val driftSecondary by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "wallpaper_drift_secondary",
    )

    Box(modifier = modifier.fillMaxSize()) {
        Crossfade(
            targetState = wallpaperOption to customWallpaperUri,
            animationSpec = tween(durationMillis = 550),
            label = "wallpaper_crossfade",
        ) { (option, customUri) ->
            when (option) {
                WallpaperOption.BLOOM -> {
                    val subtleScale = 1f + (driftPrimary * 0.045f)
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_bloom_1797170566534),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = subtleScale
                                scaleY = subtleScale
                            },
                    )
                }
                WallpaperOption.DUSK -> {
                    val subtleScale = 1f + (driftSecondary * 0.045f)
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_dusk_1797170567884),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = subtleScale
                                scaleY = subtleScale
                            },
                    )
                }
                WallpaperOption.AURORA -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF0E172A),
                                    primaryContainer.copy(alpha = 0.85f),
                                    Color(0xFF0A101D),
                                )
                            )
                        )
                        val orb1Center = Offset(
                            x = size.width * (0.16f + driftPrimary * 0.18f),
                            y = size.height * (0.20f + driftSecondary * 0.12f),
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(primary.copy(alpha = 0.58f), Color.Transparent),
                                center = orb1Center,
                                radius = size.width * 0.90f,
                            ),
                            center = orb1Center,
                            radius = size.width * 0.90f,
                        )
                        val orb2Center = Offset(
                            x = size.width * (0.88f - driftSecondary * 0.20f),
                            y = size.height * (0.64f - driftPrimary * 0.12f),
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(tertiary.copy(alpha = 0.48f), Color.Transparent),
                                center = orb2Center,
                                radius = size.width * 0.85f,
                            ),
                            center = orb2Center,
                            radius = size.width * 0.85f,
                        )
                    }
                }
                WallpaperOption.SAGE -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    surface,
                                    secondary.copy(alpha = 0.35f),
                                    primaryContainer.copy(alpha = 0.55f),
                                )
                            )
                        )
                        val shift1 = (driftPrimary - 0.5f) * 0.08f
                        val wave1 = Path().apply {
                            moveTo(0f, size.height * (0.45f + shift1))
                            cubicTo(
                                size.width * 0.35f, size.height * (0.30f - shift1),
                                size.width * 0.65f, size.height * (0.60f + shift1),
                                size.width, size.height * (0.42f - shift1),
                            )
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(wave1, color = primary.copy(alpha = 0.25f))

                        val shift2 = (driftSecondary - 0.5f) * 0.08f
                        val wave2 = Path().apply {
                            moveTo(0f, size.height * (0.68f - shift2))
                            cubicTo(
                                size.width * 0.3f, size.height * (0.78f + shift2),
                                size.width * 0.7f, size.height * (0.55f - shift2),
                                size.width, size.height * (0.72f + shift2),
                            )
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(wave2, color = tertiary.copy(alpha = 0.28f))
                    }
                }
                WallpaperOption.CONCENTRIC -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    primaryContainer.copy(alpha = 0.9f),
                                    surface,
                                    tertiaryContainer.copy(alpha = 0.75f),
                                )
                            )
                        )
                        val center = Offset(
                            x = size.width * (0.47f + driftSecondary * 0.06f),
                            y = size.height * (0.42f + driftPrimary * 0.04f),
                        )
                        val maxRadius = size.height * 0.65f
                        val pulse = 0.94f + (driftPrimary * 0.10f)
                        listOf(
                            1.0f to primary.copy(alpha = 0.14f),
                            0.76f to secondary.copy(alpha = 0.18f),
                            0.54f to tertiary.copy(alpha = 0.22f),
                            0.34f to primary.copy(alpha = 0.28f),
                            0.18f to primaryContainer.copy(alpha = 0.85f),
                        ).forEachIndexed { idx, (ratio, ringColor) ->
                            val ringPulse = if (idx % 2 == 0) pulse else (2.0f - pulse)
                            drawCircle(
                                color = ringColor,
                                radius = maxRadius * ratio * ringPulse,
                                center = center,
                            )
                        }
                    }
                }
                WallpaperOption.TERRACE -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(color = Color(0xFF101521))
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    primaryContainer.copy(alpha = 0.52f),
                                    tertiaryContainer.copy(alpha = 0.38f),
                                    Color(0xFF0C111C),
                                )
                            )
                        )
                        val layers = listOf(
                            0.28f to primary.copy(alpha = 0.22f),
                            0.46f to tertiary.copy(alpha = 0.26f),
                            0.64f to secondary.copy(alpha = 0.30f),
                            0.80f to primary.copy(alpha = 0.36f),
                        )
                        layers.forEachIndexed { idx, (startYRatio, layerColor) ->
                            val offsetSign = if (idx % 2 == 0) 1f else -1f
                            val waveShift = ((if (idx % 2 == 0) driftPrimary else driftSecondary) - 0.5f) * 0.06f
                            val path = Path().apply {
                                moveTo(0f, size.height * (startYRatio + waveShift))
                                cubicTo(
                                    size.width * 0.32f,
                                    size.height * (startYRatio - 0.08f * offsetSign - waveShift),
                                    size.width * 0.68f,
                                    size.height * (startYRatio + 0.08f * offsetSign + waveShift),
                                    size.width,
                                    size.height * (startYRatio - 0.03f - waveShift),
                                )
                                lineTo(size.width, size.height)
                                lineTo(0f, size.height)
                                close()
                            }
                            drawPath(path, color = layerColor)
                        }
                    }
                }
                WallpaperOption.CUSTOM -> {
                    if (!customUri.isNullOrBlank()) {
                        AsyncImage(
                            model = customUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_wallpaper_bloom_1797170566534),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }

        // Configurable wallpaper dim & legibility scrim
        if (dimAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = (dimAlpha + 0.06f).coerceAtMost(0.75f)),
                            0.35f to Color.Black.copy(alpha = (dimAlpha * 0.6f).coerceAtLeast(0f)),
                            0.65f to Color.Black.copy(alpha = (dimAlpha * 0.6f).coerceAtLeast(0f)),
                            1.0f to Color.Black.copy(alpha = (dimAlpha + 0.14f).coerceAtMost(0.8f)),
                        )
                    )
            )
        }
    }
}
