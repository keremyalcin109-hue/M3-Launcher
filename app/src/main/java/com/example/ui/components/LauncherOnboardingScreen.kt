package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material.icons.rounded.SwipeUp
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.R
import kotlin.math.absoluteValue
import com.example.model.AppInfo
import com.example.model.IconPackStyle
import com.example.model.LauncherPreferences
import com.example.model.M3PaletteOption
import com.example.model.WallpaperOption
import com.example.ui.theme.M3ExpressiveColors
import com.example.ui.theme.paletteSwatchColor
import kotlinx.coroutines.launch

@Composable
fun LauncherOnboardingScreen(
    preferences: LauncherPreferences,
    sampleApps: List<AppInfo>,
    onSelectIconPack: (IconPackStyle) -> Unit,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onSelectPalette: (M3PaletteOption) -> Unit,
    onOpenDefaultHomeSettings: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalPages = 4
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
    val scope = rememberCoroutineScope()

    BackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch {
            pagerState.animateScrollToPage(pagerState.currentPage - 1)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("onboarding_screen"),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: M3 Badge + Skip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.onboarding_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                if (pagerState.currentPage < totalPages - 1) {
                    TextButton(
                        onClick = onComplete,
                        modifier = Modifier.testTag("onboarding_skip_button"),
                    ) {
                        Text(stringResource(R.string.onboarding_skip))
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
            ) { page ->
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    .absoluteValue
                    .coerceIn(0f, 1f)
                val pageScale = lerp(0.92f, 1f, 1f - pageOffset)
                val pageAlpha = lerp(0.55f, 1f, 1f - pageOffset)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = pageScale
                            scaleY = pageScale
                            alpha = pageAlpha
                        },
                ) {
                    when (page) {
                        0 -> OnboardingWelcomePage(sampleApps = sampleApps)
                        1 -> OnboardingIconPackPage(
                            preferences = preferences,
                            sampleApps = sampleApps,
                            onSelectIconPack = onSelectIconPack,
                        )
                        2 -> OnboardingGesturesPage()
                        else -> OnboardingStyleFinishPage(
                            preferences = preferences,
                            onSelectWallpaper = onSelectWallpaper,
                            onSelectPalette = onSelectPalette,
                            onOpenDefaultHomeSettings = onOpenDefaultHomeSettings,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Page indicator dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(totalPages) { index ->
                    val selected = index == pagerState.currentPage
                    val width by animateDpAsState(
                        targetValue = if (selected) 24.dp else 8.dp,
                        label = "onboarding_dot_width",
                    )
                    val color by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        label = "onboarding_dot_color",
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color),
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bottom Navigation Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (pagerState.currentPage > 0) {
                    OutlinedButton(
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        },
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("onboarding_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.onboarding_back))
                    }
                }

                Button(
                    onClick = {
                        if (pagerState.currentPage < totalPages - 1) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else {
                            onComplete()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag(
                            if (pagerState.currentPage < totalPages - 1) {
                                "onboarding_next_button"
                            } else {
                                "onboarding_start_button"
                            }
                        ),
                ) {
                    Text(
                        text = stringResource(
                            if (pagerState.currentPage < totalPages - 1) {
                                R.string.onboarding_next
                            } else {
                                R.string.onboarding_start
                            }
                        ),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    if (pagerState.currentPage < totalPages - 1) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingWelcomePage(sampleApps: List<AppInfo>) {
    val floatTransition = rememberInfiniteTransition(label = "onboarding_welcome_float")
    val cardFloatY by floatTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "onboarding_card_float_y",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // Pure Material 3 Expressive mini-launcher showcase card
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationY = cardFloatY * density },
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Mini At-a-Glance M3 header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "14:27",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WbSunny,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "M3 Expressive • %100",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.size(56.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }

                // M3 Expressive circular icon showcase row (real installed app glyphs!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val realFive = sampleApps.take(5)
                    if (realFive.isNotEmpty()) {
                        realFive.forEach { app ->
                            M3ExpressiveIconSurface(
                                app = app,
                                shape = CircleShape,
                                iconSize = 48.dp,
                            )
                        }
                    } else {
                        val badges = listOf(
                            M3ExpressiveColors.Mint to Icons.Rounded.Call,
                            M3ExpressiveColors.Cobalt to Icons.Rounded.ChatBubble,
                            M3ExpressiveColors.Coral to Icons.Rounded.PhotoCamera,
                            M3ExpressiveColors.Ochre to Icons.Rounded.WbSunny,
                            M3ExpressiveColors.Iris to Icons.Rounded.MusicNote,
                        )
                        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                        badges.forEach { (tonal, icon) ->
                            Surface(
                                shape = CircleShape,
                                color = tonal.container(isDark),
                                modifier = Modifier.size(48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = tonal.onContainer(isDark),
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Mini M3 Pixel Search Pill
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.search_apps_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = stringResource(R.string.onboarding_p1_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.onboarding_p1_desc),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun OnboardingIconPackPage(
    preferences: LauncherPreferences,
    sampleApps: List<AppInfo>,
    onSelectIconPack: (IconPackStyle) -> Unit,
) {
    val previewApps = remember(sampleApps) {
        if (sampleApps.size >= 4) {
            sampleApps.take(8)
        } else {
            listOf(
                AppInfo("com.android.dialer", "", "Telefon", null, null, true, "T"),
                AppInfo("com.google.android.apps.messaging", "", "Mesajlar", null, null, true, "M"),
                AppInfo("com.android.camera2", "", "Kamera", null, null, true, "K"),
                AppInfo("com.google.android.apps.photos", "", "Fotoğraflar", null, null, true, "F"),
                AppInfo("com.android.chrome", "", "Tarayıcı", null, null, true, "T"),
                AppInfo("com.google.android.music", "", "Müzik", null, null, true, "M"),
                AppInfo("com.android.deskclock", "", "Saat", null, null, true, "S"),
                AppInfo("com.android.settings", "", "Ayarlar", null, null, true, "A"),
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                val topRow = previewApps.take(4)
                val bottomRow = previewApps.drop(4).take(4)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    topRow.forEach { app ->
                        LauncherAppItem(
                            app = app,
                            iconShape = preferences.iconShape,
                            iconPackStyle = preferences.iconPackStyle,
                            showLabel = true,
                            onLightWallpaperScrim = false,
                            onClick = {},
                            onLongClick = {},
                            iconSize = 54.dp,
                            testTagPrefix = "onboarding_preview",
                        )
                    }
                }
                if (bottomRow.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        bottomRow.forEach { app ->
                            LauncherAppItem(
                                app = app,
                                iconShape = preferences.iconShape,
                                iconPackStyle = preferences.iconPackStyle,
                                showLabel = true,
                                onLightWallpaperScrim = false,
                                onClick = {},
                                onLongClick = {},
                                iconSize = 54.dp,
                                testTagPrefix = "onboarding_preview",
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = stringResource(R.string.onboarding_p2_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.onboarding_p2_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(18.dp))

        val packs = listOf(
            IconPackStyle.M3_EXPRESSIVE to R.string.icon_pack_m3_expressive,
            IconPackStyle.MATERIAL_YOU to R.string.icon_pack_material_you,
            IconPackStyle.SYSTEM to R.string.icon_pack_system,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            packs.forEachIndexed { index, (pack, labelRes) ->
                SegmentedButton(
                    selected = preferences.iconPackStyle == pack,
                    onClick = { onSelectIconPack(pack) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = packs.size),
                    modifier = Modifier.testTag("onboarding_pack_${pack.name}"),
                ) {
                    Text(stringResource(labelRes), maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun OnboardingGesturesPage() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.onboarding_p3_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.onboarding_p3_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(22.dp))

        FeatureHighlightCard(
            icon = Icons.Rounded.SwipeUp,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            title = stringResource(R.string.onboarding_f_swipe_up_title),
            description = stringResource(R.string.onboarding_f_swipe_up_desc),
        )
        Spacer(modifier = Modifier.height(12.dp))
        FeatureHighlightCard(
            icon = Icons.Rounded.SwipeRight,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            title = stringResource(R.string.onboarding_f_swipe_right_title),
            description = stringResource(R.string.onboarding_f_swipe_right_desc),
        )
        Spacer(modifier = Modifier.height(12.dp))
        FeatureHighlightCard(
            icon = Icons.Rounded.TouchApp,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            title = stringResource(R.string.onboarding_f_long_press_title),
            description = stringResource(R.string.onboarding_f_long_press_desc),
        )
    }
}

@Composable
private fun FeatureHighlightCard(
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    title: String,
    description: String,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = containerColor,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = contentColor.copy(alpha = 0.14f),
                modifier = Modifier.size(46.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = contentColor,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.86f),
                )
            }
        }
    }
}

@Composable
private fun OnboardingStyleFinishPage(
    preferences: LauncherPreferences,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onSelectPalette: (M3PaletteOption) -> Unit,
    onOpenDefaultHomeSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(64.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.DashboardCustomize,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.onboarding_p4_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.onboarding_p4_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Wallpaper quick selector
        val presets = listOf(
            WallpaperOption.BLOOM to R.string.wallpaper_bloom,
            WallpaperOption.DUSK to R.string.wallpaper_dusk,
            WallpaperOption.AURORA to R.string.wallpaper_aurora,
            WallpaperOption.SAGE to R.string.wallpaper_sage,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            presets.forEach { (option, titleRes) ->
                val selected = preferences.wallpaperOption == option
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(106.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            shape = MaterialTheme.shapes.medium,
                        )
                        .clickable { onSelectWallpaper(option) }
                        .testTag("onboarding_wallpaper_${option.name}"),
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    when (option) {
                        WallpaperOption.BLOOM -> Image(
                            painter = painterResource(R.drawable.img_wallpaper_bloom_1797170566534),
                            contentDescription = stringResource(titleRes),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize(),
                        )
                        WallpaperOption.DUSK -> Image(
                            painter = painterResource(R.drawable.img_wallpaper_dusk_1797170567884),
                            contentDescription = stringResource(titleRes),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize(),
                        )
                        WallpaperOption.AURORA -> Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF152544), Color(0xFF3969D8), Color(0xFF006B5E))
                                    )
                                )
                        )
                        WallpaperOption.SAGE -> Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF1E392E), Color(0xFF4B8E76), Color(0xFFA8F2D3))
                                    )
                                )
                        )
                        WallpaperOption.CONCENTRIC -> Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.tertiaryContainer,
                                            MaterialTheme.colorScheme.surface,
                                        )
                                    )
                                )
                        )
                        WallpaperOption.TERRACE -> Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF152036), Color(0xFF3E63A8), Color(0xFF1A2234))
                                    )
                                )
                        )
                        WallpaperOption.CUSTOM -> Unit
                    }

                    if (selected) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(6.dp).size(22.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(3.dp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Palette swatches
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            M3PaletteOption.entries.forEach { palette ->
                val selected = preferences.paletteOption == palette
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(paletteSwatchColor(palette))
                        .border(
                            width = if (selected) 3.dp else 0.dp,
                            color = MaterialTheme.colorScheme.onSurface,
                            shape = CircleShape,
                        )
                        .clickable { onSelectPalette(palette) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        FilledTonalButton(
            onClick = onOpenDefaultHomeSettings,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_default_home_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Home,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.settings_default_home_cta))
        }
    }
}
