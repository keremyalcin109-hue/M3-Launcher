package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.MediaStore
import android.provider.Settings
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPreferencesRepository
import com.example.model.AppInfo
import com.example.model.DeviceTelemetry
import com.example.model.DoubleTapAction
import com.example.model.IconPackStyle
import com.example.model.IconShapeStyle
import com.example.model.IconSizePreset
import com.example.model.LauncherPreferences
import com.example.model.LockClockStyle
import com.example.model.M3PaletteOption
import com.example.model.ThemeMode
import com.example.model.WallpaperOption
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

data class LauncherUiState(
    val isLoading: Boolean = true,
    val isPreferencesLoaded: Boolean = false,
    val allApps: List<AppInfo> = emptyList(),
    val dockApps: List<AppInfo> = emptyList(),
    val homeApps: List<AppInfo> = emptyList(),
    val suggestedApps: List<AppInfo> = emptyList(),
    val recentApps: List<AppInfo> = emptyList(),
    val filteredDrawerApps: List<AppInfo> = emptyList(),
    val alphabetSections: List<String> = emptyList(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val searchQuery: String = "",
    val isDrawerOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val isAtAGlanceEditorOpen: Boolean = false,
    val selectedAppForMenu: AppInfo? = null,
    val isLocked: Boolean = false,
    val isPinPadVisible: Boolean = false,
    val pinError: Boolean = false,
    val isFlashlightOn: Boolean = false,
    val launchingApp: LaunchingAppState? = null,
    val resumeAnimationKey: Int = 0,
)

data class LaunchingAppState(
    val app: AppInfo,
    val sourceBounds: Rect?,
    val timestamp: Long = System.currentTimeMillis(),
)

data class LaunchActivityRequest(
    val intent: Intent,
    val packageName: String,
    val bounds: Rect?,
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appsRepo = InstalledAppsRepository(application)
    private val prefsRepo = LauncherPreferencesRepository(application)

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val _isLoading = MutableStateFlow(true)
    private val _telemetry = MutableStateFlow(DeviceTelemetry())
    private val _currentTimeMillis = MutableStateFlow(System.currentTimeMillis())
    private val _searchQuery = MutableStateFlow("")
    private val _isDrawerOpen = MutableStateFlow(false)
    private val _isSettingsOpen = MutableStateFlow(false)
    private val _isAtAGlanceEditorOpen = MutableStateFlow(false)
    private val _selectedAppForMenu = MutableStateFlow<AppInfo?>(null)
    private val _isLocked = MutableStateFlow(false)
    private val _isPinPadVisible = MutableStateFlow(false)
    private val _pinError = MutableStateFlow(false)
    private val _isFlashlightOn = MutableStateFlow(false)
    private val _hasResolvedInitialLock = MutableStateFlow(false)
    private val _launchingApp = MutableStateFlow<LaunchingAppState?>(null)
    private val _resumeAnimationKey = MutableStateFlow(0)

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _launchRequests = MutableSharedFlow<LaunchActivityRequest>(extraBufferCapacity = 4)
    val launchRequests: SharedFlow<LaunchActivityRequest> = _launchRequests.asSharedFlow()

    private val trLocale = Locale("tr", "TR")

    private val overlayFlow = combine(
        _searchQuery,
        _isDrawerOpen,
        _isSettingsOpen,
        _isAtAGlanceEditorOpen,
        _selectedAppForMenu,
    ) { query, drawerOpen, settingsOpen, editorOpen, selectedApp ->
        OverlayState(query, drawerOpen, settingsOpen, editorOpen, selectedApp)
    }

    private val lockFlow = combine(
        _isLocked,
        _isPinPadVisible,
        _pinError,
        _isFlashlightOn,
        _hasResolvedInitialLock,
    ) { locked, pinPadVisible, pinError, flashlightOn, resolvedInitialLock ->
        LockState(locked, pinPadVisible, pinError, flashlightOn, resolvedInitialLock)
    }

    private val transitionFlow = combine(
        _launchingApp,
        _resumeAnimationKey,
    ) { launchingApp, resumeKey ->
        TransitionState(launchingApp, resumeKey)
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        _isLoading,
        _allApps,
        prefsRepo.preferencesFlow,
        _telemetry,
        _currentTimeMillis,
        overlayFlow,
        lockFlow,
        transitionFlow,
    ) { values ->
        val isLoading = values[0] as Boolean
        @Suppress("UNCHECKED_CAST")
        val allApps = values[1] as List<AppInfo>
        val prefs = values[2] as LauncherPreferences
        val telemetry = values[3] as DeviceTelemetry
        val now = values[4] as Long
        val overlay = values[5] as OverlayState
        val lock = values[6] as LockState
        val transition = values[7] as TransitionState

        val appMap = allApps.associateBy { it.packageName }

        val hiddenSet = prefs.hiddenPackages.toSet()
        val visibleDrawerApps = allApps.filter { it.packageName !in hiddenSet }

        val dockApps = prefs.dockPackages.mapNotNull { appMap[it] }
        val homeApps = prefs.pinnedHomePackages.mapNotNull { appMap[it] }

        val recentApps = prefs.recentPackages
            .filter { it !in hiddenSet }
            .mapNotNull { appMap[it] }
            .take(5)

        val suggestedApps = visibleDrawerApps
            .sortedWith(
                compareByDescending<AppInfo> { prefs.launchCounts[it.packageName] ?: 0 }
                    .thenBy { pkgIndexOrMax(prefs.recentPackages, it.packageName) }
            )
            .take(5)

        val trimmedQuery = overlay.searchQuery.trim().lowercase(trLocale)
        val filtered = if (trimmedQuery.isEmpty()) {
            visibleDrawerApps
        } else {
            visibleDrawerApps.filter {
                it.label.lowercase(trLocale).contains(trimmedQuery) ||
                    it.packageName.lowercase(Locale.US).contains(trimmedQuery)
            }
        }

        val sections = visibleDrawerApps.map { it.sectionLetter }.distinct()

        LauncherUiState(
            isLoading = isLoading,
            isPreferencesLoaded = lock.hasResolvedInitialLock,
            allApps = visibleDrawerApps,
            dockApps = dockApps,
            homeApps = homeApps,
            suggestedApps = suggestedApps,
            recentApps = recentApps,
            filteredDrawerApps = filtered,
            alphabetSections = sections,
            preferences = prefs,
            telemetry = telemetry,
            currentTimeMillis = now,
            searchQuery = overlay.searchQuery,
            isDrawerOpen = overlay.isDrawerOpen,
            isSettingsOpen = overlay.isSettingsOpen,
            isAtAGlanceEditorOpen = overlay.isAtAGlanceEditorOpen,
            selectedAppForMenu = overlay.selectedAppForMenu,
            isLocked = lock.isLocked,
            isPinPadVisible = lock.isPinPadVisible,
            pinError = lock.pinError,
            isFlashlightOn = lock.isFlashlightOn,
            launchingApp = transition.launchingApp,
            resumeAnimationKey = transition.resumeAnimationKey,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(),
    )

    init {
        viewModelScope.launch {
            val initialPrefs = prefsRepo.preferencesFlow.first()
            if (initialPrefs.hasCompletedOnboarding && initialPrefs.showLockOnLaunch) {
                _isLocked.value = true
            }
            _hasResolvedInitialLock.value = true
        }
        refreshTelemetry()
        refreshApps()
        observePackageChanges()
        startClockAndTelemetryLoop()
    }

    private fun observePackageChanges() {
        viewModelScope.launch {
            appsRepo.observePackageChanges().collect {
                refreshApps()
            }
        }
    }

    private fun startClockAndTelemetryLoop() {
        viewModelScope.launch {
            while (true) {
                _currentTimeMillis.value = System.currentTimeMillis()
                _telemetry.value = appsRepo.readDeviceTelemetry()
                delay(15_000L)
            }
        }
    }

    fun refreshTelemetry() {
        _currentTimeMillis.value = System.currentTimeMillis()
        _telemetry.value = appsRepo.readDeviceTelemetry()
    }

    fun refreshApps() {
        viewModelScope.launch {
            val apps = appsRepo.loadLaunchableApps()
            _allApps.value = apps
            _isLoading.value = false

            // Auto-populate defaults on very first launch using real installed packages
            val currentPrefs = prefsRepo.preferencesFlow.first()
            if (!currentPrefs.hasInitializedDefaults && apps.isNotEmpty()) {
                val (defaultHome, defaultDock) = computeSmartDefaults(apps)
                prefsRepo.initializeDefaultLayout(defaultHome, defaultDock)
            }
        }
    }

    private fun computeSmartDefaults(apps: List<AppInfo>): Pair<List<String>, List<String>> {
        val dockKeywords = listOf("dialer", "phone", "messaging", "mms", "chrome", "browser", "camera", "photos", "gallery")
        val preferredDock = mutableListOf<AppInfo>()

        for (keyword in dockKeywords) {
            if (preferredDock.size >= 5) break
            val match = apps.firstOrNull { app ->
                app !in preferredDock && (
                    app.packageName.contains(keyword, ignoreCase = true) ||
                        app.label.contains(keyword, ignoreCase = true)
                    )
            }
            if (match != null) preferredDock.add(match)
        }
        for (app in apps) {
            if (preferredDock.size >= 4) break
            if (app !in preferredDock) preferredDock.add(app)
        }

        val remaining = apps.filter { it !in preferredDock }.take(8)
        return remaining.map { it.packageName } to preferredDock.map { it.packageName }
    }

    fun requestAppLaunch(app: AppInfo, sourceBounds: Rect? = null) {
        if (_launchingApp.value != null) return
        val ctx = getApplication<Application>()
        val intent = ctx.packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (intent == null) {
            _snackbarEvents.tryEmit(ctx.getString(R.string.msg_app_launch_error))
            return
        }
        viewModelScope.launch {
            _launchingApp.value = LaunchingAppState(app = app, sourceBounds = sourceBounds)
            _selectedAppForMenu.value = null
            delay(150L)
            _launchRequests.tryEmit(
                LaunchActivityRequest(
                    intent = intent,
                    packageName = app.packageName,
                    bounds = sourceBounds,
                )
            )
            prefsRepo.recordAppLaunch(app.packageName)
            delay(120L)
            _isDrawerOpen.value = false
            _searchQuery.value = ""
        }
    }

    fun launchApp(app: AppInfo) {
        requestAppLaunch(app = app, sourceBounds = null)
    }

    fun clearLaunchTransition() {
        _launchingApp.value = null
    }

    fun onLaunchFailed() {
        _launchingApp.value = null
        val ctx = getApplication<Application>()
        _snackbarEvents.tryEmit(ctx.getString(R.string.msg_app_launch_error))
    }

    fun onLauncherResumed(returningFromBackground: Boolean) {
        _launchingApp.value = null
        refreshTelemetry()
        if (returningFromBackground && !_isLocked.value) {
            _resumeAnimationKey.value += 1
        }
    }

    fun searchWeb(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        val ctx = getApplication<Application>()
        val uri = Uri.parse("https://www.google.com/search?q=${Uri.encode(trimmed)}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            ctx.startActivity(intent)
            _isDrawerOpen.value = false
            _searchQuery.value = ""
        }.onFailure {
            _snackbarEvents.tryEmit(ctx.getString(R.string.msg_app_launch_error))
        }
    }

    fun openAppInfo(packageName: String) {
        val ctx = getApplication<Application>()
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }
        _selectedAppForMenu.value = null
    }

    fun uninstallApp(packageName: String) {
        val ctx = getApplication<Application>()
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }
        appsRepo.clearCacheForPackage(packageName)
        _selectedAppForMenu.value = null
    }

    fun openDefaultHomeSettings() {
        val ctx = getApplication<Application>()
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }.onFailure {
            val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { ctx.startActivity(fallback) }
        }
    }

    fun openSystemSettings(action: String = Settings.ACTION_SETTINGS) {
        val ctx = getApplication<Application>()
        val intent = Intent(action).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }.onFailure {
            val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { ctx.startActivity(fallback) }
        }
    }

    fun openClockApp() {
        val ctx = getApplication<Application>()
        val intent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }.onFailure {
            val clockApp = _allApps.value.firstOrNull {
                it.packageName.contains("clock", true) || it.packageName.contains("deskclock", true)
            }
            if (clockApp != null) launchApp(clockApp)
        }
    }

    fun openCalendarApp() {
        val ctx = getApplication<Application>()
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }.onFailure {
            val calendarApp = _allApps.value.firstOrNull {
                it.packageName.contains("calendar", true)
            }
            if (calendarApp != null) launchApp(calendarApp)
        }
    }

    fun togglePinToHome(app: AppInfo) {
        val ctx = getApplication<Application>()
        val current = uiState.value.preferences.pinnedHomePackages.toMutableList()
        val msg = if (current.remove(app.packageName)) {
            ctx.getString(R.string.msg_unpinned_home, app.label)
        } else {
            current.add(app.packageName)
            ctx.getString(R.string.msg_pinned_home, app.label)
        }
        viewModelScope.launch {
            prefsRepo.setPinnedHomePackages(current)
            _snackbarEvents.tryEmit(msg)
        }
        _selectedAppForMenu.value = null
    }

    fun togglePinToDock(app: AppInfo) {
        val ctx = getApplication<Application>()
        val current = uiState.value.preferences.dockPackages.toMutableList()
        val msg = if (current.remove(app.packageName)) {
            ctx.getString(R.string.msg_unpinned_dock, app.label)
        } else {
            if (current.size >= 5) {
                _snackbarEvents.tryEmit(ctx.getString(R.string.msg_dock_full, 5))
                _selectedAppForMenu.value = null
                return
            }
            current.add(app.packageName)
            ctx.getString(R.string.msg_pinned_dock, app.label)
        }
        viewModelScope.launch {
            prefsRepo.setDockPackages(current)
            _snackbarEvents.tryEmit(msg)
        }
        _selectedAppForMenu.value = null
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openDrawer(focusSearch: Boolean = false) {
        _isDrawerOpen.value = true
        if (!focusSearch && _searchQuery.value.isNotEmpty()) {
            _searchQuery.value = ""
        }
    }

    fun closeDrawer() {
        _isDrawerOpen.value = false
        _searchQuery.value = ""
    }

    fun setSettingsOpen(open: Boolean) {
        _isSettingsOpen.value = open
    }

    fun setAtAGlanceEditorOpen(open: Boolean) {
        _isAtAGlanceEditorOpen.value = open
    }

    fun selectAppForMenu(app: AppInfo?) {
        _selectedAppForMenu.value = app
    }

    fun saveAtAGlanceNote(note: String) {
        viewModelScope.launch {
            prefsRepo.setAtAGlanceNote(note)
        }
        _isAtAGlanceEditorOpen.value = false
    }

    fun setIconPackStyle(style: IconPackStyle) {
        viewModelScope.launch { prefsRepo.setIconPackStyle(style) }
    }

    fun completeOnboarding() {
        viewModelScope.launch { prefsRepo.setOnboardingCompleted(true) }
    }

    fun replayOnboarding() {
        _isSettingsOpen.value = false
        viewModelScope.launch { prefsRepo.setOnboardingCompleted(false) }
    }

    fun setIconShape(shape: IconShapeStyle) {
        viewModelScope.launch { prefsRepo.setIconShape(shape) }
    }

    fun setIconSizePreset(preset: IconSizePreset) {
        viewModelScope.launch { prefsRepo.setIconSizePreset(preset) }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch { prefsRepo.setGridColumns(columns) }
    }

    fun setShowHomeLabels(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowHomeLabels(show) }
    }

    fun setShowDrawerLabels(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowDrawerLabels(show) }
    }

    fun setShowSuggestedApps(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowSuggestedApps(show) }
    }

    fun setShowSearchBar(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowSearchBar(show) }
    }

    fun setShowDockBackground(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowDockBackground(show) }
    }

    fun setShowBriefingPage(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowBriefingPage(show) }
    }

    fun setShowAtAGlanceGreeting(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowAtAGlanceGreeting(show) }
    }

    fun setUse24HourClock(use24Hour: Boolean) {
        viewModelScope.launch { prefsRepo.setUse24HourClock(use24Hour) }
    }

    fun setWallpaper(option: WallpaperOption, customUri: String? = null) {
        viewModelScope.launch { prefsRepo.setWallpaperOption(option, customUri) }
    }

    fun setWallpaperDimPercent(percent: Int) {
        viewModelScope.launch { prefsRepo.setWallpaperDimPercent(percent) }
    }

    fun setPalette(palette: M3PaletteOption) {
        viewModelScope.launch { prefsRepo.setPaletteOption(palette) }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setUseDynamicColor(enabled) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setDoubleTapAction(action: DoubleTapAction) {
        viewModelScope.launch { prefsRepo.setDoubleTapAction(action) }
    }

    fun setShowLockStatusChips(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowLockStatusChips(show) }
    }

    fun hideAppFromDrawer(app: AppInfo) {
        val ctx = getApplication<Application>()
        val updated = (uiState.value.preferences.hiddenPackages + app.packageName).distinct()
        viewModelScope.launch {
            prefsRepo.setHiddenPackages(updated)
            _snackbarEvents.tryEmit(ctx.getString(R.string.msg_app_hidden, app.label))
        }
        _selectedAppForMenu.value = null
    }

    fun unhideAllApps() {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            prefsRepo.setHiddenPackages(emptyList())
            _snackbarEvents.tryEmit(ctx.getString(R.string.msg_unhidden_all))
        }
    }

    fun performDoubleTapAction() {
        when (uiState.value.preferences.doubleTapAction) {
            DoubleTapAction.LOCK_SCREEN -> lockScreen()
            DoubleTapAction.OPEN_DRAWER -> openDrawer(focusSearch = false)
            DoubleTapAction.OPEN_SETTINGS -> setSettingsOpen(true)
            DoubleTapAction.NONE -> Unit
        }
    }

    fun setShowLockOnLaunch(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowLockOnLaunch(enabled) }
    }

    fun setLockClockStyle(style: LockClockStyle) {
        viewModelScope.launch { prefsRepo.setLockClockStyle(style) }
    }

    fun saveLockPin(rawPin: String) {
        val ctx = getApplication<Application>()
        if (rawPin.length != 4 || rawPin.any { !it.isDigit() }) return
        viewModelScope.launch {
            prefsRepo.setLockPin(rawPin)
            _snackbarEvents.tryEmit(ctx.getString(R.string.msg_pin_saved))
        }
    }

    fun clearLockPin() {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            prefsRepo.setLockPin("")
            _snackbarEvents.tryEmit(ctx.getString(R.string.msg_pin_cleared))
        }
    }

    fun lockScreen() {
        _isDrawerOpen.value = false
        _isSettingsOpen.value = false
        _isAtAGlanceEditorOpen.value = false
        _selectedAppForMenu.value = null
        _isPinPadVisible.value = false
        _pinError.value = false
        _isLocked.value = true
    }

    fun requestUnlock() {
        if (uiState.value.preferences.lockPinHash.isBlank()) {
            _isPinPadVisible.value = false
            _pinError.value = false
            _isLocked.value = false
        } else {
            _pinError.value = false
            _isPinPadVisible.value = true
        }
    }

    fun dismissPinPad() {
        _isPinPadVisible.value = false
        _pinError.value = false
    }

    fun submitPinAttempt(pin: String) {
        val expectedHash = uiState.value.preferences.lockPinHash
        if (expectedHash.isBlank() || prefsRepo.hashPin(pin) == expectedHash) {
            _isLocked.value = false
            _isPinPadVisible.value = false
            _pinError.value = false
        } else {
            _pinError.value = true
        }
    }

    fun clearPinError() {
        _pinError.value = false
    }

    fun toggleFlashlight() {
        val ctx = getApplication<Application>()
        val cameraManager = ctx.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        if (cameraManager == null) {
            _snackbarEvents.tryEmit(ctx.getString(R.string.lock_flashlight_unavailable))
            return
        }
        val torchCameraId = runCatching {
            cameraManager.cameraIdList.firstOrNull { id ->
                val characteristics = cameraManager.getCameraCharacteristics(id)
                characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()

        if (torchCameraId == null) {
            _snackbarEvents.tryEmit(ctx.getString(R.string.lock_flashlight_unavailable))
            return
        }

        val nextState = !_isFlashlightOn.value
        runCatching {
            cameraManager.setTorchMode(torchCameraId, nextState)
            _isFlashlightOn.value = nextState
        }.onFailure {
            _isFlashlightOn.value = false
            _snackbarEvents.tryEmit(ctx.getString(R.string.lock_flashlight_unavailable))
        }
    }

    fun launchCameraFromLock() {
        val ctx = getApplication<Application>()
        val cameraIntent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching {
            ctx.startActivity(cameraIntent)
            true
        }.getOrDefault(false)

        if (!launched) {
            val cameraApp = _allApps.value.firstOrNull {
                it.packageName.contains("camera", ignoreCase = true)
            }
            if (cameraApp != null) {
                launchApp(cameraApp)
            } else {
                _snackbarEvents.tryEmit(ctx.getString(R.string.lock_camera_unavailable))
            }
        }
    }

    fun resetDefaultLayout() {
        val apps = _allApps.value
        if (apps.isEmpty()) return
        val (defaultHome, defaultDock) = computeSmartDefaults(apps)
        viewModelScope.launch {
            prefsRepo.resetDefaultLayout(defaultHome, defaultDock)
        }
    }

    private fun pkgIndexOrMax(list: List<String>, pkg: String): Int {
        val idx = list.indexOf(pkg)
        return if (idx >= 0) idx else Int.MAX_VALUE
    }

    private data class OverlayState(
        val searchQuery: String,
        val isDrawerOpen: Boolean,
        val isSettingsOpen: Boolean,
        val isAtAGlanceEditorOpen: Boolean,
        val selectedAppForMenu: AppInfo?,
    )

    private data class LockState(
        val isLocked: Boolean,
        val isPinPadVisible: Boolean,
        val pinError: Boolean,
        val isFlashlightOn: Boolean,
        val hasResolvedInitialLock: Boolean,
    )

    private data class TransitionState(
        val launchingApp: LaunchingAppState?,
        val resumeAnimationKey: Int,
    )
}
