package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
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
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppInfo
import com.example.model.IconPackStyle
import com.example.model.IconShapeStyle
import com.example.model.IconSizePreset

@Composable
fun PixelDockAndSearch(
    dockApps: List<AppInfo>,
    pageCount: Int,
    currentPage: Int,
    iconShape: IconShapeStyle,
    iconPackStyle: IconPackStyle,
    onAppClick: (AppInfo, Rect?) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    onSearchBarClick: () -> Unit,
    onOpenDrawerClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSizePreset: IconSizePreset = IconSizePreset.MEDIUM,
    showSearchBar: Boolean = true,
    showDockBackground: Boolean = true,
) {
    val chevronTransition = rememberInfiniteTransition(label = "dock_chevron_bob")
    val chevronOffsetY by chevronTransition.animateFloat(
        initialValue = 1.5f,
        targetValue = -3.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dock_chevron_offset",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                )
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // M3 Expressive Page Indicator Pill
        if (pageCount > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 10.dp),
            ) {
                repeat(pageCount) { index ->
                    val isSelected = index == currentPage
                    val width by animateDpAsState(
                        targetValue = if (isSelected) 20.dp else 7.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "page_dot_width",
                    )
                    val color by animateColorAsState(
                        targetValue = if (isSelected) {
                            Color.White
                        } else {
                            Color.White.copy(alpha = 0.42f)
                        },
                        label = "page_dot_color",
                    )
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color),
                    )
                }
            }
        }

        // Translucent M3 Expressive Dock Pill (or floating borderless icons)
        if (dockApps.isNotEmpty()) {
            val dockIconSize = iconDpForPreset(iconSizePreset, 54.dp)
            val dockBgAlpha by animateFloatAsState(
                targetValue = if (showDockBackground) 0.62f else 0f,
                animationSpec = tween(durationMillis = 280),
                label = "dock_bg_alpha",
            )
            val dockElevation by animateDpAsState(
                targetValue = if (showDockBackground) 4.dp else 0.dp,
                label = "dock_bg_elevation",
            )
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = dockBgAlpha),
                tonalElevation = dockElevation,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    dockApps.forEach { app ->
                        LauncherAppItem(
                            app = app,
                            iconShape = iconShape,
                            iconPackStyle = iconPackStyle,
                            showLabel = false,
                            onLightWallpaperScrim = true,
                            onBoundsClick = { bounds -> onAppClick(app, bounds) },
                            onLongClick = { onAppLongClick(app) },
                            iconSize = dockIconSize,
                            testTagPrefix = "dock_app",
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Signature Pixel Launcher Bottom Search Pill + Drawer Handle
        AnimatedVisibility(
            visible = showSearchBar,
            enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
            exit = shrinkVertically(spring(stiffness = Spring.StiffnessMedium)) + fadeOut(),
        ) {
            val searchInteraction = remember { MutableInteractionSource() }
            val searchPressed by searchInteraction.collectIsPressedAsState()
            val searchScale by animateFloatAsState(
                targetValue = if (searchPressed) 0.97f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "search_pill_scale",
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
                    tonalElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .graphicsLayer {
                            scaleX = searchScale
                            scaleY = searchScale
                        }
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = searchInteraction,
                            indication = null,
                            onClick = onSearchBarClick,
                        )
                        .testTag("pixel_search_pill"),
                ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = stringResource(R.string.search_apps_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )

                    IconButton(
                        onClick = onOpenSettingsClick,
                        modifier = Modifier.testTag("search_bar_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.settings_cd),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    IconButton(
                        onClick = onOpenDrawerClick,
                        modifier = Modifier.testTag("open_drawer_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = stringResource(R.string.open_drawer_cd),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            }
        }

        IconButton(
            onClick = onOpenDrawerClick,
            modifier = Modifier
                .size(32.dp)
                .graphicsLayer { translationY = chevronOffsetY * density }
                .testTag("drawer_chevron_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowUp,
                contentDescription = stringResource(R.string.open_drawer_cd),
                tint = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
