package com.example.ui.components

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DoubleTapAction
import com.example.model.IconPackStyle
import com.example.model.IconShapeStyle
import com.example.model.IconSizePreset
import com.example.model.LauncherPreferences
import com.example.model.LockClockStyle
import com.example.model.M3PaletteOption
import com.example.model.ThemeMode
import com.example.model.WallpaperOption
import com.example.ui.theme.paletteSwatchColor
import kotlin.math.roundToInt

private enum class SettingsTab(val labelRes: Int) {
    ALL(R.string.settings_tab_all),
    APPEARANCE(R.string.settings_tab_appearance),
    ICONS(R.string.settings_tab_icons),
    HOME(R.string.settings_tab_home),
    LOCK(R.string.settings_tab_lock),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherSettingsSheet(
    preferences: LauncherPreferences,
    onDismiss: () -> Unit,
    onSelectWallpaper: (WallpaperOption, String?) -> Unit,
    onChangeWallpaperDim: (Int) -> Unit,
    onSelectPalette: (M3PaletteOption) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectIconPack: (IconPackStyle) -> Unit,
    onSelectIconShape: (IconShapeStyle) -> Unit,
    onSelectIconSizePreset: (IconSizePreset) -> Unit,
    onSelectGridColumns: (Int) -> Unit,
    onToggleHomeLabels: (Boolean) -> Unit,
    onToggleDrawerLabels: (Boolean) -> Unit,
    onToggleSuggestedApps: (Boolean) -> Unit,
    onToggleSearchBar: (Boolean) -> Unit,
    onToggleDockBackground: (Boolean) -> Unit,
    onToggleBriefingPage: (Boolean) -> Unit,
    onToggleAtAGlanceGreeting: (Boolean) -> Unit,
    onToggle24HourClock: (Boolean) -> Unit,
    onSelectDoubleTapAction: (DoubleTapAction) -> Unit,
    onUnhideAllApps: () -> Unit,
    onToggleLockOnLaunch: (Boolean) -> Unit,
    onSelectLockClockStyle: (LockClockStyle) -> Unit,
    onToggleLockStatusChips: (Boolean) -> Unit,
    onSaveLockPin: (String) -> Unit,
    onClearLockPin: () -> Unit,
    onLockNow: () -> Unit,
    onOpenDefaultHomeSettings: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onResetLayout: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(SettingsTab.ALL) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onSelectWallpaper(WallpaperOption.CUSTOM, uri.toString())
            }
        },
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("launcher_settings_sheet"),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )

                    // Category Filter Tabs
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SettingsTab.entries) { tab ->
                            FilterChip(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("settings_tab_${tab.name}"),
                            )
                        }
                    }
                }
            }

            // APPEARANCE: Wallpaper, Dim & Palette
            if (activeTab == SettingsTab.ALL || activeTab == SettingsTab.APPEARANCE) {
                item(key = "section_wallpaper") {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Palette,
                        title = stringResource(R.string.settings_wallpaper_section),
                        modifier = Modifier.animateItem(
                            fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.testTag("pick_photo_wallpaper_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.settings_pick_photo))
                            }
                        }

                        val presets = listOf(
                            WallpaperOption.BLOOM to R.string.wallpaper_bloom,
                            WallpaperOption.DUSK to R.string.wallpaper_dusk,
                            WallpaperOption.CONCENTRIC to R.string.wallpaper_concentric,
                            WallpaperOption.TERRACE to R.string.wallpaper_terrace,
                            WallpaperOption.AURORA to R.string.wallpaper_aurora,
                            WallpaperOption.SAGE to R.string.wallpaper_sage,
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(presets) { (option, titleRes) ->
                                val selected = preferences.wallpaperOption == option
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(84.dp)
                                        .clip(MaterialTheme.shapes.medium)
                                        .clickable { onSelectWallpaper(option, null) }
                                        .testTag("wallpaper_preset_${option.name}"),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 84.dp, height = 122.dp)
                                            .clip(MaterialTheme.shapes.medium)
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.outlineVariant
                                                },
                                                shape = MaterialTheme.shapes.medium,
                                            ),
                                        contentAlignment = Alignment.BottomEnd,
                                    ) {
                                        WallpaperPreviewThumb(option)

                                        if (selected) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .padding(6.dp)
                                                    .size(22.dp),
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
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(titleRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        // Wallpaper Dim Slider
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.settings_wallpaper_dim, preferences.wallpaperDimPercent),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Slider(
                                value = preferences.wallpaperDimPercent.toFloat(),
                                onValueChange = { onChangeWallpaperDim(it.roundToInt()) },
                                valueRange = 0f..60f,
                                steps = 11,
                                modifier = Modifier.testTag("slider_wallpaper_dim"),
                            )
                        }
                    }
                }

                item(key = "section_palette") {
                    SettingsSectionCard(
                        icon = Icons.Rounded.AutoAwesome,
                        title = stringResource(R.string.settings_palette_section),
                        modifier = Modifier.animateItem(
                            fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        ),
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            items(M3PaletteOption.entries) { palette ->
                                val selected = !preferences.useDynamicColor && preferences.paletteOption == palette
                                val swatchColor = paletteSwatchColor(palette)
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(
                                            width = if (selected) 3.dp else 0.dp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            shape = CircleShape,
                                        )
                                        .clickable {
                                            onToggleDynamicColor(false)
                                            onSelectPalette(palette)
                                        }
                                        .testTag("palette_${palette.name}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                        )
                                    }
                                }
                            }
                        }

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            SettingSwitchRow(
                                title = stringResource(R.string.settings_dynamic_color),
                                checked = preferences.useDynamicColor,
                                onCheckedChange = onToggleDynamicColor,
                                testTag = "switch_dynamic_color",
                            )
                        }

                        Text(
                            text = stringResource(R.string.settings_theme_mode),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val modes = listOf(
                            ThemeMode.SYSTEM to R.string.theme_system,
                            ThemeMode.LIGHT to R.string.theme_light,
                            ThemeMode.DARK to R.string.theme_dark,
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            modes.forEachIndexed { index, (mode, labelRes) ->
                                SegmentedButton(
                                    selected = preferences.themeMode == mode,
                                    onClick = { onSelectThemeMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                                ) {
                                    Text(stringResource(labelRes))
                                }
                            }
                        }
                    }
                }
            }

            // ICONS & GRID SECTION
            if (activeTab == SettingsTab.ALL || activeTab == SettingsTab.ICONS) {
                item(key = "section_icons") {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Widgets,
                        title = stringResource(R.string.settings_icon_style_section),
                        modifier = Modifier.animateItem(
                            fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        ),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_icon_pack),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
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
                                    modifier = Modifier.testTag("settings_pack_${pack.name}"),
                                ) {
                                    Text(stringResource(labelRes), maxLines = 1)
                                }
                            }
                        }
                        Text(
                            text = stringResource(R.string.settings_icon_pack_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Text(
                            text = stringResource(R.string.settings_icon_shape),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val shapes = listOf(
                            IconShapeStyle.CIRCLE to R.string.shape_circle,
                            IconShapeStyle.SQUIRCLE to R.string.shape_squircle,
                            IconShapeStyle.ROUNDED_SQUARE to R.string.shape_rounded_square,
                            IconShapeStyle.PEBBLE to R.string.shape_pebble,
                            IconShapeStyle.TEARDROP to R.string.shape_teardrop,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(shapes) { (shapeStyle, labelRes) ->
                                FilterChip(
                                    selected = preferences.iconShape == shapeStyle,
                                    onClick = { onSelectIconShape(shapeStyle) },
                                    label = { Text(stringResource(labelRes)) },
                                    modifier = Modifier.testTag("settings_shape_${shapeStyle.name}"),
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.settings_icon_size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val sizes = listOf(
                            IconSizePreset.COMPACT to R.string.icon_size_compact,
                            IconSizePreset.MEDIUM to R.string.icon_size_medium,
                            IconSizePreset.LARGE to R.string.icon_size_large,
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            sizes.forEachIndexed { index, (preset, labelRes) ->
                                SegmentedButton(
                                    selected = preferences.iconSizePreset == preset,
                                    onClick = { onSelectIconSizePreset(preset) },
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = sizes.size),
                                    modifier = Modifier.testTag("settings_icon_size_${preset.name}"),
                                ) {
                                    Text(stringResource(labelRes), maxLines = 1)
                                }
                            }
                        }

                        Text(
                            text = stringResource(R.string.settings_grid_columns),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            listOf(4, 5).forEachIndexed { index, count ->
                                SegmentedButton(
                                    selected = preferences.gridColumns == count,
                                    onClick = { onSelectGridColumns(count) },
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = 2),
                                ) {
                                    Text("${count}x")
                                }
                            }
                        }

                        SettingSwitchRow(
                            title = stringResource(R.string.settings_show_labels),
                            checked = preferences.showHomeLabels,
                            onCheckedChange = onToggleHomeLabels,
                            testTag = "switch_home_labels",
                        )

                        SettingSwitchRow(
                            title = stringResource(R.string.settings_show_drawer_labels),
                            checked = preferences.showDrawerLabels,
                            onCheckedChange = onToggleDrawerLabels,
                            testTag = "switch_drawer_labels",
                        )
                    }
                }
            }

            // HOME, DOCK & GESTURES SECTION
            if (activeTab == SettingsTab.ALL || activeTab == SettingsTab.HOME) {
                item(key = "section_home") {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Tune,
                        title = stringResource(R.string.settings_home_section),
                        modifier = Modifier.animateItem(
                            fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        ),
                    ) {
                        SettingSwitchRow(
                            title = stringResource(R.string.settings_show_search_bar),
                            checked = preferences.showSearchBar,
                            onCheckedChange = onToggleSearchBar,
                            testTag = "switch_search_bar",
                        )

                        SettingSwitchRow(
                            title = stringResource(R.string.settings_show_dock_bg),
                            checked = preferences.showDockBackground,
                            onCheckedChange = onToggleDockBackground,
                            testTag = "switch_dock_background",
                        )

                        SettingSwitchRow(
                            title = stringResource(R.string.settings_show_briefing),
                            checked = preferences.showBriefingPage,
                            onCheckedChange = onToggleBriefingPage,
                            testTag = "switch_briefing_page",
                        )

                        SettingSwitchRow(
                            title = stringResource(R.string.settings_show_suggested_apps),
                            checked = preferences.showSuggestedApps,
                            onCheckedChange = onToggleSuggestedApps,
                            testTag = "switch_suggested_apps",
                        )

                        SettingSwitchRow(
                            title = stringResource(R.string.settings_show_greeting),
                            checked = preferences.showAtAGlanceGreeting,
                            onCheckedChange = onToggleAtAGlanceGreeting,
                            testTag = "switch_at_a_glance_greeting",
                        )

                        SettingSwitchRow(
                            title = stringResource(R.string.settings_24h_clock),
                            checked = preferences.use24HourClock,
                            onCheckedChange = onToggle24HourClock,
                            testTag = "switch_24h_clock",
                        )

                        Text(
                            text = stringResource(R.string.settings_double_tap),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val doubleTapOptions = listOf(
                            DoubleTapAction.LOCK_SCREEN to R.string.double_tap_lock,
                            DoubleTapAction.OPEN_DRAWER to R.string.double_tap_drawer,
                            DoubleTapAction.OPEN_SETTINGS to R.string.double_tap_settings,
                            DoubleTapAction.NONE to R.string.double_tap_none,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(doubleTapOptions) { (action, labelRes) ->
                                FilterChip(
                                    selected = preferences.doubleTapAction == action,
                                    onClick = { onSelectDoubleTapAction(action) },
                                    label = { Text(stringResource(labelRes)) },
                                    modifier = Modifier.testTag("settings_double_tap_${action.name}"),
                                )
                            }
                        }

                        if (preferences.hiddenPackages.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.settings_hidden_apps_count,
                                        preferences.hiddenPackages.size,
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FilledTonalButton(
                                    onClick = onUnhideAllApps,
                                    modifier = Modifier.testTag("settings_unhide_all_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.settings_unhide_all))
                                }
                            }
                        }
                    }
                }
            }

            // LOCK SCREEN SECTION
            if (activeTab == SettingsTab.ALL || activeTab == SettingsTab.LOCK) {
                item(key = "section_lock") {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Lock,
                        title = stringResource(R.string.settings_lock_section),
                        modifier = Modifier.animateItem(
                            fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        ),
                    ) {
                        FilledTonalButton(
                            onClick = onLockNow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_lock_now_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.settings_lock_now))
                        }

                        SettingSwitchRow(
                            title = stringResource(R.string.settings_lock_on_launch),
                            checked = preferences.showLockOnLaunch,
                            onCheckedChange = onToggleLockOnLaunch,
                            testTag = "switch_lock_on_launch",
                        )

                        SettingSwitchRow(
                            title = stringResource(R.string.settings_lock_status_chips),
                            checked = preferences.showLockStatusChips,
                            onCheckedChange = onToggleLockStatusChips,
                            testTag = "switch_lock_status_chips",
                        )

                        Text(
                            text = stringResource(R.string.settings_lock_clock_style),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val clockStyles = listOf(
                            LockClockStyle.STACKED to R.string.lock_clock_stacked,
                            LockClockStyle.CLASSIC to R.string.lock_clock_classic,
                            LockClockStyle.PILL to R.string.lock_clock_pill,
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            clockStyles.forEachIndexed { index, (style, labelRes) ->
                                SegmentedButton(
                                    selected = preferences.lockClockStyle == style,
                                    onClick = { onSelectLockClockStyle(style) },
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = clockStyles.size),
                                    modifier = Modifier.testTag("settings_lock_clock_${style.name}"),
                                ) {
                                    Text(stringResource(labelRes), maxLines = 1)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = { showPinSetupDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_set_pin_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Pin,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (preferences.lockPinHash.isBlank()) {
                                        stringResource(R.string.settings_lock_pin_set)
                                    } else {
                                        stringResource(R.string.settings_lock_pin_change)
                                    },
                                    maxLines = 1,
                                )
                            }

                            if (preferences.lockPinHash.isNotBlank()) {
                                TextButton(
                                    onClick = onClearLockPin,
                                    modifier = Modifier.testTag("settings_clear_pin_button"),
                                ) {
                                    Text(stringResource(R.string.settings_lock_pin_clear))
                                }
                            }
                        }
                    }
                }
            }

            // Actions Footer
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 26.dp),
                ) {
                    Button(
                        onClick = onOpenDefaultHomeSettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("set_default_launcher_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_default_home_cta))
                    }

                    OutlinedButton(
                        onClick = onReplayOnboarding,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("replay_onboarding_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_replay_onboarding))
                    }

                    OutlinedButton(
                        onClick = onResetLayout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_layout_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_reset_layout))
                    }
                }
            }
        }
    }

    if (showPinSetupDialog) {
        var pinInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinSetupDialog = false },
            title = { Text(stringResource(R.string.settings_lock_pin_dialog_title)) },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { raw ->
                        pinInput = raw.filter(Char::isDigit).take(4)
                    },
                    placeholder = { Text(stringResource(R.string.settings_lock_pin_dialog_hint)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lock_pin_setup_input"),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveLockPin(pinInput)
                        showPinSetupDialog = false
                    },
                    enabled = pinInput.length == 4,
                    modifier = Modifier.testTag("lock_pin_setup_save"),
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinSetupDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(32.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            content()
        }
    }
}

@Composable
private fun WallpaperPreviewThumb(option: WallpaperOption) {
    when (option) {
        WallpaperOption.BLOOM -> Image(
            painter = painterResource(R.drawable.img_wallpaper_bloom_1797170566534),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(122.dp),
        )
        WallpaperOption.DUSK -> Image(
            painter = painterResource(R.drawable.img_wallpaper_dusk_1797170567884),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(122.dp),
        )
        WallpaperOption.AURORA -> Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(122.dp)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF152544), Color(0xFF3969D8), Color(0xFF006B5E))
                    )
                )
        )
        WallpaperOption.SAGE -> Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(122.dp)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF1E392E), Color(0xFF4B8E76), Color(0xFFA8F2D3))
                    )
                )
        )
        WallpaperOption.CONCENTRIC -> Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(122.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiaryContainer,
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                    )
                )
        )
        WallpaperOption.TERRACE -> Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(122.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF152036), Color(0xFF3E63A8), Color(0xFF1A2234))
                    )
                )
        )
        WallpaperOption.CUSTOM -> Unit
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    subtitle: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
