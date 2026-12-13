package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DoubleTapAction
import com.example.model.IconPackStyle
import com.example.model.IconShapeStyle
import com.example.model.IconSizePreset
import com.example.model.LauncherPreferences
import com.example.model.LockClockStyle
import com.example.model.M3PaletteOption
import com.example.model.ThemeMode
import com.example.model.WallpaperOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "m3_launcher_prefs")

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val PINNED_HOME = stringPreferencesKey("pinned_home_packages")
        val DOCK_APPS = stringPreferencesKey("dock_packages")
        val HIDDEN_APPS = stringPreferencesKey("hidden_packages")
        val INITIALIZED_DEFAULTS = booleanPreferencesKey("initialized_defaults")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LAUNCH_COUNTS = stringPreferencesKey("launch_counts_json")
        val RECENT_APPS = stringPreferencesKey("recent_packages")
        val ICON_PACK_STYLE = stringPreferencesKey("icon_pack_style")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ICON_SIZE_PRESET = stringPreferencesKey("icon_size_preset")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val SHOW_HOME_LABELS = booleanPreferencesKey("show_home_labels")
        val SHOW_DRAWER_LABELS = booleanPreferencesKey("show_drawer_labels")
        val SHOW_SUGGESTED_APPS = booleanPreferencesKey("show_suggested_apps")
        val SHOW_SEARCH_BAR = booleanPreferencesKey("show_search_bar")
        val SHOW_DOCK_BACKGROUND = booleanPreferencesKey("show_dock_background")
        val SHOW_BRIEFING_PAGE = booleanPreferencesKey("show_briefing_page")
        val SHOW_AT_A_GLANCE_GREETING = booleanPreferencesKey("show_at_a_glance_greeting")
        val USE_24_HOUR_CLOCK = booleanPreferencesKey("use_24_hour_clock")
        val WALLPAPER_OPTION = stringPreferencesKey("wallpaper_option")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val WALLPAPER_DIM_PERCENT = intPreferencesKey("wallpaper_dim_percent")
        val PALETTE_OPTION = stringPreferencesKey("palette_option")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AT_A_GLANCE_NOTE = stringPreferencesKey("at_a_glance_note")
        val DOUBLE_TAP_ACTION = stringPreferencesKey("double_tap_action")
        val SHOW_LOCK_ON_LAUNCH = booleanPreferencesKey("show_lock_on_launch")
        val LOCK_CLOCK_STYLE = stringPreferencesKey("lock_clock_style")
        val SHOW_LOCK_STATUS_CHIPS = booleanPreferencesKey("show_lock_status_chips")
        val LOCK_PIN_HASH = stringPreferencesKey("lock_pin_hash")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.launcherDataStore.data.map { prefs ->
        LauncherPreferences(
            pinnedHomePackages = decodeStringList(prefs[Keys.PINNED_HOME]),
            dockPackages = decodeStringList(prefs[Keys.DOCK_APPS]),
            hiddenPackages = decodeStringList(prefs[Keys.HIDDEN_APPS]),
            hasInitializedDefaults = prefs[Keys.INITIALIZED_DEFAULTS] ?: false,
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            launchCounts = decodeCountMap(prefs[Keys.LAUNCH_COUNTS]),
            recentPackages = decodeStringList(prefs[Keys.RECENT_APPS]),
            iconPackStyle = enumValueOrDefault(prefs[Keys.ICON_PACK_STYLE], IconPackStyle.M3_EXPRESSIVE),
            iconShape = enumValueOrDefault(prefs[Keys.ICON_SHAPE], IconShapeStyle.CIRCLE),
            iconSizePreset = enumValueOrDefault(prefs[Keys.ICON_SIZE_PRESET], IconSizePreset.MEDIUM),
            gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(4, 5),
            showHomeLabels = prefs[Keys.SHOW_HOME_LABELS] ?: true,
            showDrawerLabels = prefs[Keys.SHOW_DRAWER_LABELS] ?: true,
            showSuggestedApps = prefs[Keys.SHOW_SUGGESTED_APPS] ?: true,
            showSearchBar = prefs[Keys.SHOW_SEARCH_BAR] ?: true,
            showDockBackground = prefs[Keys.SHOW_DOCK_BACKGROUND] ?: true,
            showBriefingPage = prefs[Keys.SHOW_BRIEFING_PAGE] ?: true,
            showAtAGlanceGreeting = prefs[Keys.SHOW_AT_A_GLANCE_GREETING] ?: true,
            use24HourClock = prefs[Keys.USE_24_HOUR_CLOCK] ?: true,
            wallpaperOption = enumValueOrDefault(prefs[Keys.WALLPAPER_OPTION], WallpaperOption.BLOOM),
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            wallpaperDimPercent = (prefs[Keys.WALLPAPER_DIM_PERCENT] ?: 25).coerceIn(0, 60),
            paletteOption = enumValueOrDefault(prefs[Keys.PALETTE_OPTION], M3PaletteOption.PIXEL_BLUE),
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            themeMode = enumValueOrDefault(prefs[Keys.THEME_MODE], ThemeMode.SYSTEM),
            atAGlanceNote = prefs[Keys.AT_A_GLANCE_NOTE] ?: "",
            doubleTapAction = enumValueOrDefault(prefs[Keys.DOUBLE_TAP_ACTION], DoubleTapAction.LOCK_SCREEN),
            showLockOnLaunch = prefs[Keys.SHOW_LOCK_ON_LAUNCH] ?: true,
            lockClockStyle = enumValueOrDefault(prefs[Keys.LOCK_CLOCK_STYLE], LockClockStyle.STACKED),
            showLockStatusChips = prefs[Keys.SHOW_LOCK_STATUS_CHIPS] ?: true,
            lockPinHash = prefs[Keys.LOCK_PIN_HASH] ?: "",
        )
    }

    suspend fun initializeDefaultLayout(homePackages: List<String>, dockPackages: List<String>) {
        context.launcherDataStore.edit { prefs ->
            if (prefs[Keys.INITIALIZED_DEFAULTS] != true) {
                prefs[Keys.PINNED_HOME] = encodeStringList(homePackages)
                prefs[Keys.DOCK_APPS] = encodeStringList(dockPackages)
                prefs[Keys.INITIALIZED_DEFAULTS] = true
            }
        }
    }

    suspend fun resetDefaultLayout(homePackages: List<String>, dockPackages: List<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.PINNED_HOME] = encodeStringList(homePackages)
            prefs[Keys.DOCK_APPS] = encodeStringList(dockPackages)
            prefs[Keys.INITIALIZED_DEFAULTS] = true
        }
    }

    suspend fun setPinnedHomePackages(packages: List<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.PINNED_HOME] = encodeStringList(packages.distinct())
        }
    }

    suspend fun setDockPackages(packages: List<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.DOCK_APPS] = encodeStringList(packages.distinct().take(5))
        }
    }

    suspend fun recordAppLaunch(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val currentCounts = decodeCountMap(prefs[Keys.LAUNCH_COUNTS]).toMutableMap()
            currentCounts[packageName] = (currentCounts[packageName] ?: 0) + 1
            prefs[Keys.LAUNCH_COUNTS] = encodeCountMap(currentCounts)

            val recent = decodeStringList(prefs[Keys.RECENT_APPS]).toMutableList()
            recent.remove(packageName)
            recent.add(0, packageName)
            prefs[Keys.RECENT_APPS] = encodeStringList(recent.take(12))
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.launcherDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setIconPackStyle(style: IconPackStyle) {
        context.launcherDataStore.edit { it[Keys.ICON_PACK_STYLE] = style.name }
    }

    suspend fun setIconShape(shape: IconShapeStyle) {
        context.launcherDataStore.edit { it[Keys.ICON_SHAPE] = shape.name }
    }

    suspend fun setGridColumns(columns: Int) {
        context.launcherDataStore.edit { it[Keys.GRID_COLUMNS] = columns.coerceIn(4, 5) }
    }

    suspend fun setShowHomeLabels(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_HOME_LABELS] = show }
    }

    suspend fun setShowBriefingPage(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_BRIEFING_PAGE] = show }
    }

    suspend fun setWallpaperOption(option: WallpaperOption, customUri: String? = null) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_OPTION] = option.name
            if (customUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = customUri
            }
        }
    }

    suspend fun setPaletteOption(palette: M3PaletteOption) {
        context.launcherDataStore.edit { it[Keys.PALETTE_OPTION] = palette.name }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.launcherDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAtAGlanceNote(note: String) {
        context.launcherDataStore.edit { it[Keys.AT_A_GLANCE_NOTE] = note.trim() }
    }

    suspend fun setShowLockOnLaunch(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_LOCK_ON_LAUNCH] = enabled }
    }

    suspend fun setLockClockStyle(style: LockClockStyle) {
        context.launcherDataStore.edit { it[Keys.LOCK_CLOCK_STYLE] = style.name }
    }

    suspend fun setLockPin(rawPin: String) {
        val hash = if (rawPin.isBlank()) "" else sha256(rawPin)
        context.launcherDataStore.edit { it[Keys.LOCK_PIN_HASH] = hash }
    }

    suspend fun setHiddenPackages(packages: List<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.HIDDEN_APPS] = encodeStringList(packages.distinct())
        }
    }

    suspend fun setIconSizePreset(preset: IconSizePreset) {
        context.launcherDataStore.edit { it[Keys.ICON_SIZE_PRESET] = preset.name }
    }

    suspend fun setShowDrawerLabels(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_DRAWER_LABELS] = show }
    }

    suspend fun setShowSuggestedApps(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_SUGGESTED_APPS] = show }
    }

    suspend fun setShowSearchBar(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_SEARCH_BAR] = show }
    }

    suspend fun setShowDockBackground(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_DOCK_BACKGROUND] = show }
    }

    suspend fun setShowAtAGlanceGreeting(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_AT_A_GLANCE_GREETING] = show }
    }

    suspend fun setUse24HourClock(use24Hour: Boolean) {
        context.launcherDataStore.edit { it[Keys.USE_24_HOUR_CLOCK] = use24Hour }
    }

    suspend fun setWallpaperDimPercent(percent: Int) {
        context.launcherDataStore.edit { it[Keys.WALLPAPER_DIM_PERCENT] = percent.coerceIn(0, 60) }
    }

    suspend fun setDoubleTapAction(action: DoubleTapAction) {
        context.launcherDataStore.edit { it[Keys.DOUBLE_TAP_ACTION] = action.name }
    }

    suspend fun setShowLockStatusChips(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_LOCK_STATUS_CHIPS] = show }
    }

    fun hashPin(rawPin: String): String = sha256(rawPin)

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun encodeStringList(items: List<String>): String {
        val array = JSONArray()
        items.forEach { array.put(it) }
        return array.toString()
    }

    private fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val item = array.optString(i)
                    if (item.isNotBlank()) add(item)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeCountMap(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun decodeCountMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, obj.optInt(key, 0))
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
