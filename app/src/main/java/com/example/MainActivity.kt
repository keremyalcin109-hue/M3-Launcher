package com.example

import android.app.ActivityOptions
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import com.example.model.AppInfo
import com.example.model.DoubleTapAction
import com.example.ui.LauncherUiState
import com.example.ui.LauncherViewModel
import com.example.ui.components.AppActionsSheet
import com.example.ui.components.AppDrawerSheet
import com.example.ui.components.AppLaunchOverlay
import com.example.ui.components.AtAGlanceWidget
import com.example.ui.components.BriefingPage
import com.example.ui.components.LauncherAppItem
import com.example.ui.components.LauncherOnboardingScreen
import com.example.ui.components.LauncherSettingsSheet
import com.example.ui.components.LockScreenOverlay
import com.example.ui.components.PixelDockAndSearch
import com.example.ui.components.WallpaperBackground
import com.example.ui.components.iconDpForPreset
import com.example.ui.theme.M3LauncherTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()
    private var hasLeftForeground = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }
            val context = LocalContext.current
            val rootView = LocalView.current

            LaunchedEffect(Unit) {
                viewModel.snackbarEvents.collect { message ->
                    snackbarHostState.showSnackbar(message)
                }
            }

            LaunchedEffect(Unit) {
                viewModel.launchRequests.collect { request ->
                    val bounds = request.bounds
                    val optionsBundle = if (bounds != null && rootView.width > 0 && rootView.height > 0) {
                        runCatching {
                            ActivityOptions.makeClipRevealAnimation(
                                rootView,
                                bounds.left.roundToInt().coerceIn(0, (rootView.width - 1).coerceAtLeast(0)),
                                bounds.top.roundToInt().coerceIn(0, (rootView.height - 1).coerceAtLeast(0)),
                                bounds.width.roundToInt().coerceAtLeast(1),
                                bounds.height.roundToInt().coerceAtLeast(1),
                            ).toBundle()
                        }.getOrNull()
                    } else {
                        null
                    }

                    val launched = runCatching {
                        if (optionsBundle != null) {
                            context.startActivity(request.intent, optionsBundle)
                        } else {
                            context.startActivity(request.intent)
                        }
                        true
                    }.getOrElse {
                        runCatching {
                            context.startActivity(request.intent)
                            true
                        }.getOrDefault(false)
                    }

                    if (!launched) {
                        viewModel.onLaunchFailed()
                    }
                }
            }

            LaunchedEffect(uiState.launchingApp?.timestamp) {
                if (uiState.launchingApp != null) {
                    delay(950L)
                    viewModel.clearLaunchTransition()
                }
            }

            M3LauncherTheme(
                paletteOption = uiState.preferences.paletteOption,
                themeMode = uiState.preferences.themeMode,
                useDynamicColor = uiState.preferences.useDynamicColor,
            ) {
                when {
                    !uiState.isPreferencesLoaded -> {
                        WallpaperBackground(
                            wallpaperOption = uiState.preferences.wallpaperOption,
                            customWallpaperUri = uiState.preferences.customWallpaperUri,
                        )
                    }
                    !uiState.preferences.hasCompletedOnboarding -> {
                        LauncherOnboardingScreen(
                            preferences = uiState.preferences,
                            sampleApps = (uiState.dockApps + uiState.homeApps + uiState.allApps)
                                .distinctBy { it.packageName },
                            onSelectIconPack = viewModel::setIconPackStyle,
                            onSelectWallpaper = { option -> viewModel.setWallpaper(option, null) },
                            onSelectPalette = viewModel::setPalette,
                            onOpenDefaultHomeSettings = viewModel::openDefaultHomeSettings,
                            onComplete = viewModel::completeOnboarding,
                        )
                    }
                    else -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            LauncherRootScreen(
                                uiState = uiState,
                                snackbarHostState = snackbarHostState,
                                viewModel = viewModel,
                            )

                            AnimatedVisibility(
                                visible = uiState.isLocked,
                                enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 6 }),
                                exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 4 }),
                            ) {
                                LockScreenOverlay(
                                    currentTimeMillis = uiState.currentTimeMillis,
                                    telemetry = uiState.telemetry,
                                    customNote = uiState.preferences.atAGlanceNote,
                                    clockStyle = uiState.preferences.lockClockStyle,
                                    wallpaperOption = uiState.preferences.wallpaperOption,
                                    customWallpaperUri = uiState.preferences.customWallpaperUri,
                                    hasPinSet = uiState.preferences.lockPinHash.isNotBlank(),
                                    isPinPadVisible = uiState.isPinPadVisible,
                                    pinError = uiState.pinError,
                                    isFlashlightOn = uiState.isFlashlightOn,
                                    snackbarHostState = snackbarHostState,
                                    onRequestUnlock = viewModel::requestUnlock,
                                    onDismissPinPad = viewModel::dismissPinPad,
                                    onSubmitPin = viewModel::submitPinAttempt,
                                    onClearPinError = viewModel::clearPinError,
                                    onToggleFlashlight = viewModel::toggleFlashlight,
                                    onLaunchCamera = viewModel::launchCameraFromLock,
                                    wallpaperDimPercent = uiState.preferences.wallpaperDimPercent,
                                    use24HourClock = uiState.preferences.use24HourClock,
                                    showStatusChips = uiState.preferences.showLockStatusChips,
                                )
                            }

                            val launching = uiState.launchingApp
                            if (launching != null && !uiState.isLocked) {
                                AppLaunchOverlay(
                                    launchingState = launching,
                                    iconShape = uiState.preferences.iconShape,
                                    iconPackStyle = uiState.preferences.iconPackStyle,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        hasLeftForeground = true
    }

    override fun onResume() {
        super.onResume()
        viewModel.onLauncherResumed(returningFromBackground = hasLeftForeground)
        hasLeftForeground = false
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LauncherRootScreen(
    uiState: LauncherUiState,
    snackbarHostState: SnackbarHostState,
    viewModel: LauncherViewModel,
) {
    var focusSearchOnOpen by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val prefs = uiState.preferences

    val appsPerPage = prefs.gridColumns * 3
    val homeAppPages: List<List<AppInfo>> = remember(uiState.homeApps, appsPerPage) {
        if (uiState.homeApps.isEmpty()) {
            listOf(emptyList())
        } else {
            uiState.homeApps.chunked(appsPerPage)
        }
    }

    val hasBriefing = prefs.showBriefingPage
    val totalPages = (if (hasBriefing) 1 else 0) + homeAppPages.size
    val defaultHomePageIndex = if (hasBriefing) 1 else 0

    val pagerState = rememberPagerState(
        initialPage = defaultHomePageIndex.coerceIn(0, (totalPages - 1).coerceAtLeast(0)),
        pageCount = { totalPages },
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            if (!uiState.isLocked) {
                SnackbarHost(hostState = snackbarHostState)
            }
        },
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Dynamic Wallpaper Backdrop
            WallpaperBackground(
                wallpaperOption = prefs.wallpaperOption,
                customWallpaperUri = prefs.customWallpaperUri,
                dimPercent = prefs.wallpaperDimPercent,
            )

            // Main Home Workspace + Dock (subtly scales & dims when App Drawer or App Launch opens)
            val returnSettleScale = remember { Animatable(1f) }
            var previousLocked by remember { mutableStateOf(uiState.isLocked) }

            LaunchedEffect(uiState.resumeAnimationKey) {
                if (uiState.resumeAnimationKey > 0) {
                    returnSettleScale.snapTo(1.06f)
                    returnSettleScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    )
                }
            }

            LaunchedEffect(uiState.isLocked) {
                if (previousLocked && !uiState.isLocked) {
                    returnSettleScale.snapTo(1.05f)
                    returnSettleScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    )
                }
                previousLocked = uiState.isLocked
            }

            val workspaceScale by animateFloatAsState(
                targetValue = when {
                    uiState.launchingApp != null -> 0.94f
                    uiState.isDrawerOpen -> 0.94f
                    else -> 1f
                },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                label = "workspace_drawer_scale",
            )
            val workspaceAlpha by animateFloatAsState(
                targetValue = if (uiState.isDrawerOpen) 0.55f else 1f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "workspace_drawer_alpha",
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val combinedScale = workspaceScale * returnSettleScale.value
                        scaleX = combinedScale
                        scaleY = combinedScale
                        alpha = workspaceAlpha
                    }
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .pointerInput(Unit) {
                        var dragAccumulated = 0f
                        detectVerticalDragGestures(
                            onDragStart = { dragAccumulated = 0f },
                            onVerticalDrag = { _, dragAmount ->
                                dragAccumulated += dragAmount
                                if (dragAccumulated < -110f && !uiState.isDrawerOpen) {
                                    focusSearchOnOpen = false
                                    viewModel.openDrawer(focusSearch = false)
                                }
                            },
                        )
                    }
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                        onDoubleClick = {
                            if (prefs.doubleTapAction != DoubleTapAction.NONE) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            viewModel.performDoubleTapAction()
                        },
                        onLongClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.setSettingsOpen(true)
                        },
                    ),
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("home_horizontal_pager"),
                ) { pageIndex ->
                    val pageOffset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction)
                        .absoluteValue
                        .coerceIn(0f, 1f)
                    val pageScale = lerp(0.93f, 1f, 1f - pageOffset)
                    val pageAlpha = lerp(0.62f, 1f, 1f - pageOffset)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = pageScale
                                scaleY = pageScale
                                alpha = pageAlpha
                            },
                    ) {
                        if (hasBriefing && pageIndex == 0) {
                            BriefingPage(
                                telemetry = uiState.telemetry,
                                recentApps = uiState.recentApps,
                                quickNote = prefs.atAGlanceNote,
                                iconShape = prefs.iconShape,
                                iconPackStyle = prefs.iconPackStyle,
                                onAppClick = viewModel::requestAppLaunch,
                                onAppLongClick = viewModel::selectAppForMenu,
                                onOpenWallpaperSettings = { viewModel.setSettingsOpen(true) },
                                onOpenSystemSettings = viewModel::openSystemSettings,
                                onEditNoteClick = { viewModel.setAtAGlanceEditorOpen(true) },
                                onLockScreen = viewModel::lockScreen,
                            )
                        } else {
                            val homeSliceIndex = if (hasBriefing) pageIndex - 1 else pageIndex
                            val pageApps = homeAppPages.getOrElse(homeSliceIndex) { emptyList() }
                            val isPrimaryHome = homeSliceIndex == 0

                            HomeGridPage(
                                isPrimaryHome = isPrimaryHome,
                                isLoading = uiState.isLoading,
                                apps = pageApps,
                                uiState = uiState,
                                onAppClick = viewModel::requestAppLaunch,
                                onAppLongClick = viewModel::selectAppForMenu,
                                onClockClick = viewModel::openClockApp,
                                onDateClick = viewModel::openCalendarApp,
                                onNoteClick = { viewModel.setAtAGlanceEditorOpen(true) },
                                onSettingsClick = { viewModel.setSettingsOpen(true) },
                                onLockClick = viewModel::lockScreen,
                            )
                        }
                    }
                }

                // Bottom Pixel Dock & Search Pill
                PixelDockAndSearch(
                    dockApps = uiState.dockApps,
                    pageCount = totalPages,
                    currentPage = pagerState.currentPage,
                    iconShape = prefs.iconShape,
                    iconPackStyle = prefs.iconPackStyle,
                    onAppClick = viewModel::requestAppLaunch,
                    onAppLongClick = viewModel::selectAppForMenu,
                    onSearchBarClick = {
                        focusSearchOnOpen = true
                        viewModel.openDrawer(focusSearch = true)
                    },
                    onOpenDrawerClick = {
                        focusSearchOnOpen = false
                        viewModel.openDrawer(focusSearch = false)
                    },
                    onOpenSettingsClick = { viewModel.setSettingsOpen(true) },
                    iconSizePreset = prefs.iconSizePreset,
                    showSearchBar = prefs.showSearchBar,
                    showDockBackground = prefs.showDockBackground,
                )
            }

            // Slide-up App Drawer Overlay
            AnimatedVisibility(
                visible = uiState.isDrawerOpen,
                enter = slideInVertically(
                    initialOffsetY = { (it * 0.35f).toInt() },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ) + fadeIn() + scaleIn(initialScale = 0.96f),
                exit = slideOutVertically(
                    targetOffsetY = { (it * 0.45f).toInt() },
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                ) + fadeOut() + scaleOut(targetScale = 0.96f),
            ) {
                AppDrawerSheet(
                    allApps = uiState.allApps,
                    filteredApps = uiState.filteredDrawerApps,
                    suggestedApps = uiState.suggestedApps,
                    alphabetSections = uiState.alphabetSections,
                    searchQuery = uiState.searchQuery,
                    requestSearchFocus = focusSearchOnOpen,
                    iconShape = prefs.iconShape,
                    iconPackStyle = prefs.iconPackStyle,
                    onSearchQueryChange = viewModel::setSearchQuery,
                    onSearchWeb = viewModel::searchWeb,
                    onAppClick = viewModel::requestAppLaunch,
                    onAppLongClick = viewModel::selectAppForMenu,
                    onClose = viewModel::closeDrawer,
                    iconSizePreset = prefs.iconSizePreset,
                    showDrawerLabels = prefs.showDrawerLabels,
                    showSuggestedApps = prefs.showSuggestedApps,
                )
            }

            // Long-press App Actions Bottom Sheet
            val selectedApp = uiState.selectedAppForMenu
            if (selectedApp != null) {
                AppActionsSheet(
                    app = selectedApp,
                    isPinnedToHome = selectedApp.packageName in prefs.pinnedHomePackages,
                    isPinnedToDock = selectedApp.packageName in prefs.dockPackages,
                    iconShape = prefs.iconShape,
                    iconPackStyle = prefs.iconPackStyle,
                    onDismiss = { viewModel.selectAppForMenu(null) },
                    onTogglePinHome = { viewModel.togglePinToHome(selectedApp) },
                    onTogglePinDock = { viewModel.togglePinToDock(selectedApp) },
                    onHideFromDrawer = { viewModel.hideAppFromDrawer(selectedApp) },
                    onOpenAppInfo = { viewModel.openAppInfo(selectedApp.packageName) },
                    onUninstall = { viewModel.uninstallApp(selectedApp.packageName) },
                )
            }

            // Wallpaper & Style Customization Sheet
            if (uiState.isSettingsOpen) {
                LauncherSettingsSheet(
                    preferences = prefs,
                    onDismiss = { viewModel.setSettingsOpen(false) },
                    onSelectWallpaper = viewModel::setWallpaper,
                    onChangeWallpaperDim = viewModel::setWallpaperDimPercent,
                    onSelectPalette = viewModel::setPalette,
                    onToggleDynamicColor = viewModel::setUseDynamicColor,
                    onSelectThemeMode = viewModel::setThemeMode,
                    onSelectIconPack = viewModel::setIconPackStyle,
                    onSelectIconShape = viewModel::setIconShape,
                    onSelectIconSizePreset = viewModel::setIconSizePreset,
                    onSelectGridColumns = viewModel::setGridColumns,
                    onToggleHomeLabels = viewModel::setShowHomeLabels,
                    onToggleDrawerLabels = viewModel::setShowDrawerLabels,
                    onToggleSuggestedApps = viewModel::setShowSuggestedApps,
                    onToggleSearchBar = viewModel::setShowSearchBar,
                    onToggleDockBackground = viewModel::setShowDockBackground,
                    onToggleBriefingPage = viewModel::setShowBriefingPage,
                    onToggleAtAGlanceGreeting = viewModel::setShowAtAGlanceGreeting,
                    onToggle24HourClock = viewModel::setUse24HourClock,
                    onSelectDoubleTapAction = viewModel::setDoubleTapAction,
                    onUnhideAllApps = viewModel::unhideAllApps,
                    onToggleLockOnLaunch = viewModel::setShowLockOnLaunch,
                    onSelectLockClockStyle = viewModel::setLockClockStyle,
                    onToggleLockStatusChips = viewModel::setShowLockStatusChips,
                    onSaveLockPin = viewModel::saveLockPin,
                    onClearLockPin = viewModel::clearLockPin,
                    onLockNow = viewModel::lockScreen,
                    onOpenDefaultHomeSettings = viewModel::openDefaultHomeSettings,
                    onReplayOnboarding = viewModel::replayOnboarding,
                    onResetLayout = viewModel::resetDefaultLayout,
                )
            }

            // At a Glance Note Editor Dialog
            if (uiState.isAtAGlanceEditorOpen) {
                AtAGlanceNoteDialog(
                    initialNote = prefs.atAGlanceNote,
                    onDismiss = { viewModel.setAtAGlanceEditorOpen(false) },
                    onSave = viewModel::saveAtAGlanceNote,
                )
            }
        }
    }
}

@Composable
private fun HomeGridPage(
    isPrimaryHome: Boolean,
    isLoading: Boolean,
    apps: List<AppInfo>,
    uiState: LauncherUiState,
    onAppClick: (AppInfo, Rect?) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    onClockClick: () -> Unit,
    onDateClick: () -> Unit,
    onNoteClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLockClick: () -> Unit,
) {
    val prefs = uiState.preferences

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 8.dp),
    ) {
        if (isPrimaryHome) {
            AtAGlanceWidget(
                currentTimeMillis = uiState.currentTimeMillis,
                telemetry = uiState.telemetry,
                customNote = prefs.atAGlanceNote,
                onClockClick = onClockClick,
                onDateClick = onDateClick,
                onNoteClick = onNoteClick,
                onSettingsClick = onSettingsClick,
                onLockClick = onLockClick,
                showGreeting = prefs.showAtAGlanceGreeting,
                use24HourClock = prefs.use24HourClock,
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        } else if (apps.isEmpty()) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                Text(
                    text = stringResource(R.string.empty_home_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(18.dp),
                )
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val adaptiveColumns = if (maxWidth >= 600.dp) {
                    (prefs.gridColumns + 2).coerceAtMost(7)
                } else {
                    prefs.gridColumns
                }
                val homeIconSize = iconDpForPreset(prefs.iconSizePreset, 56.dp)

                LazyVerticalGrid(
                    columns = GridCells.Fixed(adaptiveColumns),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    userScrollEnabled = false,
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        LauncherAppItem(
                            app = app,
                            iconShape = prefs.iconShape,
                            iconPackStyle = prefs.iconPackStyle,
                            showLabel = prefs.showHomeLabels,
                            onLightWallpaperScrim = true,
                            onBoundsClick = { bounds -> onAppClick(app, bounds) },
                            onLongClick = { onAppLongClick(app) },
                            iconSize = homeIconSize,
                            modifier = Modifier.animateItem(
                                fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                placementSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                            ),
                            testTagPrefix = "home_app",
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun AtAGlanceNoteDialog(
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var noteText by remember(initialNote) { mutableStateOf(initialNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.at_a_glance_edit_title)) },
        text = {
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                placeholder = { Text(stringResource(R.string.at_a_glance_note_hint)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("at_a_glance_note_input"),
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(noteText) },
                modifier = Modifier.testTag("at_a_glance_save_button"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
