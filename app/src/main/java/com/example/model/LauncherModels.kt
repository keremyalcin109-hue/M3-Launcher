package com.example.model

import androidx.compose.ui.graphics.ImageBitmap

data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val iconBitmap: ImageBitmap?,
    val glyphBitmap: ImageBitmap? = null,
    val isSystemApp: Boolean,
    val sectionLetter: String,
)

enum class IconShapeStyle {
    CIRCLE,
    SQUIRCLE,
    ROUNDED_SQUARE,
    PEBBLE,
    TEARDROP,
}

enum class IconSizePreset {
    COMPACT,
    MEDIUM,
    LARGE,
}

enum class IconPackStyle {
    M3_EXPRESSIVE,
    MATERIAL_YOU,
    SYSTEM,
}

enum class WallpaperOption {
    BLOOM,
    DUSK,
    AURORA,
    SAGE,
    CONCENTRIC,
    TERRACE,
    CUSTOM,
}

enum class M3PaletteOption {
    PIXEL_BLUE,
    SAGE_MINT,
    TERRACOTTA,
    LAVENDER,
    AMBER,
    OCEAN_TEAL,
    ROSE_BERRY,
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class LockClockStyle {
    STACKED,
    CLASSIC,
    PILL,
}

enum class DoubleTapAction {
    LOCK_SCREEN,
    OPEN_DRAWER,
    OPEN_SETTINGS,
    NONE,
}

enum class NetworkStatus {
    WIFI,
    CELLULAR,
    OFFLINE,
}

data class DeviceTelemetry(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val freeStorageGb: Double = 0.0,
    val totalStorageGb: Double = 0.0,
    val networkStatus: NetworkStatus = NetworkStatus.WIFI,
)

data class LauncherPreferences(
    val pinnedHomePackages: List<String> = emptyList(),
    val dockPackages: List<String> = emptyList(),
    val hiddenPackages: List<String> = emptyList(),
    val hasInitializedDefaults: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val launchCounts: Map<String, Int> = emptyMap(),
    val recentPackages: List<String> = emptyList(),
    val iconPackStyle: IconPackStyle = IconPackStyle.M3_EXPRESSIVE,
    val iconShape: IconShapeStyle = IconShapeStyle.CIRCLE,
    val iconSizePreset: IconSizePreset = IconSizePreset.MEDIUM,
    val gridColumns: Int = 4,
    val showHomeLabels: Boolean = true,
    val showDrawerLabels: Boolean = true,
    val showSuggestedApps: Boolean = true,
    val showSearchBar: Boolean = true,
    val showDockBackground: Boolean = true,
    val showBriefingPage: Boolean = true,
    val showAtAGlanceGreeting: Boolean = true,
    val use24HourClock: Boolean = true,
    val wallpaperOption: WallpaperOption = WallpaperOption.BLOOM,
    val customWallpaperUri: String? = null,
    val wallpaperDimPercent: Int = 25,
    val paletteOption: M3PaletteOption = M3PaletteOption.PIXEL_BLUE,
    val useDynamicColor: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val atAGlanceNote: String = "",
    val doubleTapAction: DoubleTapAction = DoubleTapAction.LOCK_SCREEN,
    val showLockOnLaunch: Boolean = true,
    val lockClockStyle: LockClockStyle = LockClockStyle.STACKED,
    val showLockStatusChips: Boolean = true,
    val lockPinHash: String = "",
)
