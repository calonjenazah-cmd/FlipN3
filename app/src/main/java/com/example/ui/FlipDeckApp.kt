package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.CoverScreenShortcutHelper
import com.example.data.SwipeUpAction
import com.example.ui.components.AppActionSheet
import com.example.ui.components.CoverTopHeader
import com.example.ui.components.QuickSearchOverlay
import com.example.ui.screens.AllAppsPage
import com.example.ui.screens.FavoritesPage
import com.example.ui.screens.SettingsPage
import com.example.ui.theme.FlipDeckTheme
import com.example.ui.theme.IceCyan
import com.example.ui.theme.JadeEmerald
import com.example.viewmodel.LauncherUiState
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FlipDeckApp(
    viewModel: LauncherViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setCoverNotificationEnabled(true)
        } else {
            viewModel.showStatusMessage("Izin notifikasi ditolak. Aktifkan di Info Aplikasi agar pintasan Cover bekerja.")
        }
    }

    val handleToggleCoverNotification: (Boolean) -> Unit = { enable ->
        if (!enable) {
            viewModel.setCoverNotificationEnabled(false)
        } else if (CoverScreenShortcutHelper.hasNotificationPermission(context)) {
            viewModel.setCoverNotificationEnabled(true)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.setCoverNotificationEnabled(true)
        }
    }

    val handleRequestAddQuickTile: () -> Unit = {
        viewModel.requestAddQuickTile(context)
    }

    LaunchedEffect(uiState.statusMessage) {
        if (uiState.statusMessage != null) {
            delay(2400L)
            viewModel.clearStatusMessage()
        }
    }

    FlipDeckTheme(amoledTrueBlack = uiState.preferences.amoledTrueBlack) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val isWideEnoughForSim = maxWidth >= 370.dp && !uiState.diagnostics.isLikelyCoverDisplay
            val showN3PreviewShell = uiState.preferences.coverPreviewMode && isWideEnoughForSim
            val isCompactCover = showN3PreviewShell || maxWidth < 360.dp || uiState.diagnostics.isLikelyCoverDisplay

            if (showN3PreviewShell) {
                // Authentic OPPO Find N3 Flip 3.26" vertical 17:9 cover screen preview bezel
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    JadeEmerald.copy(alpha = 0.08f),
                                    Color(0xFF040607)
                                ),
                                radius = 900f
                            )
                        )
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(vertical = 14.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Text(
                            text = "Pratinjau Layar Eksternal OPPO Find N3 Flip (3.26\" • 17:9)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .widthIn(max = 310.dp)
                                .fillMaxWidth(0.84f)
                                .weight(1f)
                                .clip(RoundedCornerShape(34.dp))
                                .background(MaterialTheme.colorScheme.background)
                                .border(
                                    width = 2.5.dp,
                                    brush = Brush.linearGradient(
                                        listOf(
                                            JadeEmerald.copy(alpha = 0.55f),
                                            IceCyan.copy(alpha = 0.35f),
                                            MaterialTheme.colorScheme.outline
                                        )
                                    ),
                                    shape = RoundedCornerShape(34.dp)
                                )
                        ) {
                            FlipDeckShellContent(
                                uiState = uiState,
                                viewModel = viewModel,
                                isCompactCover = true,
                                isInsidePreviewFrame = true,
                                canToggleCoverPreview = true,
                                onLaunchApp = { app -> viewModel.launchApp(context, app) },
                                onOpenDisplaySettings = { viewModel.openDisplaySettings(context) },
                                onRequestAddQuickTile = handleRequestAddQuickTile,
                                onToggleCoverNotification = handleToggleCoverNotification
                            )
                        }
                    }
                }
            } else {
                // Full edge-to-edge launcher experience (auto-adapts for real Cover Screen, Phone, or Tablet)
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    FlipDeckShellContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        isCompactCover = isCompactCover,
                        isInsidePreviewFrame = false,
                        canToggleCoverPreview = isWideEnoughForSim,
                        onLaunchApp = { app -> viewModel.launchApp(context, app) },
                        onOpenDisplaySettings = { viewModel.openDisplaySettings(context) },
                        onRequestAddQuickTile = handleRequestAddQuickTile,
                        onToggleCoverNotification = handleToggleCoverNotification,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp)
                    )
                }
            }

            // Long-press app action bottom sheet
            uiState.selectedAppForActions?.let { selected ->
                AppActionSheet(
                    entry = selected,
                    iconCache = viewModel.iconCache,
                    isPinned = selected.packageName in uiState.preferences.pinnedPackages,
                    onDismiss = { viewModel.selectAppForActions(null) },
                    onLaunchWithMode = { mode -> viewModel.launchApp(context, selected, mode) },
                    onTogglePin = { viewModel.togglePin(selected.packageName) },
                    onMovePin = { dir -> viewModel.movePinned(selected.packageName, dir) },
                    onHideApp = { viewModel.setAppHidden(selected.packageName, true) },
                    onOpenAppInfo = { viewModel.openAppInfo(context, selected) }
                )
            }
        }
    }
}

@Composable
private fun FlipDeckShellContent(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
    isCompactCover: Boolean,
    isInsidePreviewFrame: Boolean,
    canToggleCoverPreview: Boolean,
    onLaunchApp: (com.example.data.AppEntry) -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onRequestAddQuickTile: () -> Unit,
    onToggleCoverNotification: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    // Back button returns smoothly from All Apps / Settings back to Quick Favorites page
    BackHandler(enabled = pagerState.currentPage != 0 && !uiState.isSearchOpen) {
        scope.launch {
            pagerState.animateScrollToPage(0)
        }
    }

    val topGlowColor = JadeEmerald.copy(alpha = if (uiState.preferences.amoledTrueBlack) 0.09f else 0.14f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(topGlowColor, Color.Transparent),
                        center = Offset(size.width * 0.2f, 0f),
                        radius = size.width * 0.9f
                    ),
                    radius = size.width * 0.9f,
                    center = Offset(size.width * 0.2f, 0f)
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (!isInsidePreviewFrame) Modifier.statusBarsPadding() else Modifier.padding(top = 6.dp))
        ) {
            // Pull-down gesture handle + top cover header
            var headerDragAccumulated by remember { mutableFloatStateOf(0f) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(uiState.preferences.swipeDownSearch) {
                        if (!uiState.preferences.swipeDownSearch) return@pointerInput
                        detectVerticalDragGestures(
                            onDragStart = { headerDragAccumulated = 0f },
                            onVerticalDrag = { _, dragAmount ->
                                headerDragAccumulated += dragAmount
                                if (headerDragAccumulated > 58f) {
                                    headerDragAccumulated = -9999f
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.openSearch()
                                }
                            },
                            onDragEnd = { headerDragAccumulated = 0f },
                            onDragCancel = { headerDragAccumulated = 0f }
                        )
                    }
            ) {
                // Subtle pull-down gesture handle bar
                if (uiState.preferences.swipeDownSearch) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(3.5.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outline)
                        )
                    }
                }

                CoverTopHeader(
                    isCompactCover = isCompactCover,
                    isCoverDisplayDetected = uiState.diagnostics.isLikelyCoverDisplay,
                    isCoverPreviewEnabled = uiState.preferences.coverPreviewMode,
                    canToggleCoverPreview = canToggleCoverPreview,
                    onOpenSearch = viewModel::openSearch,
                    onToggleCoverPreview = {
                        viewModel.setCoverPreviewMode(!uiState.preferences.coverPreviewMode)
                    }
                )
            }

            // 3-Page Responsive Swipeable Launcher Deck
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("launcher_pager")
            ) { page ->
                when (page) {
                    0 -> FavoritesPage(
                        isLoading = uiState.isLoading,
                        favoriteApps = uiState.favoriteApps,
                        recentApps = uiState.recentApps,
                        suggestedApps = uiState.visibleApps,
                        preferences = uiState.preferences,
                        iconCache = viewModel.iconCache,
                        isCompactCover = isCompactCover,
                        isCoverDisplayDetected = uiState.diagnostics.isLikelyCoverDisplay,
                        onLaunchApp = onLaunchApp,
                        onLongPressApp = viewModel::selectAppForActions,
                        onQuickPinApp = { app -> viewModel.togglePin(app.packageName) },
                        onOpenAllApps = {
                            scope.launch { pagerState.animateScrollToPage(1) }
                        },
                        onClearRecents = viewModel::clearRecents,
                        onRequestAddQuickTile = onRequestAddQuickTile,
                        onToggleCoverNotification = onToggleCoverNotification
                    )
                    1 -> AllAppsPage(
                        isLoading = uiState.isLoading,
                        apps = uiState.visibleApps,
                        preferences = uiState.preferences,
                        iconCache = viewModel.iconCache,
                        isCompactCover = isCompactCover,
                        onLaunchApp = onLaunchApp,
                        onLongPressApp = viewModel::selectAppForActions,
                        onToggleListView = {
                            viewModel.setListViewMode(!uiState.preferences.listViewMode)
                        },
                        onRefresh = viewModel::refreshInstalledApps
                    )
                    else -> SettingsPage(
                        preferences = uiState.preferences,
                        diagnostics = uiState.diagnostics,
                        hiddenApps = uiState.hiddenApps,
                        iconCache = viewModel.iconCache,
                        isCompactCover = isCompactCover,
                        onSetGridColumns = viewModel::setGridColumns,
                        onSetIconSize = viewModel::setIconSize,
                        onSetShowLabels = viewModel::setShowAppLabels,
                        onSetAmoledBlack = viewModel::setAmoledTrueBlack,
                        onSetCoverPreview = viewModel::setCoverPreviewMode,
                        onSetSwipeDownSearch = viewModel::setSwipeDownSearch,
                        onSetSwipeUpAction = viewModel::setSwipeUpAction,
                        onSetLaunchMode = viewModel::setLaunchMode,
                        onUnhideApp = { pkg -> viewModel.setAppHidden(pkg, false) },
                        onRequestAddQuickTile = onRequestAddQuickTile,
                        onToggleCoverNotification = onToggleCoverNotification,
                        onOpenDisplaySettings = onOpenDisplaySettings
                    )
                }
            }
        }

        // Floating Gesture-Aware Bottom Navigation Pill
        var dockSwipeUpAccum by remember { mutableFloatStateOf(0f) }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .then(if (!isInsidePreviewFrame) Modifier.navigationBarsPadding() else Modifier)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(26.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .pointerInput(uiState.preferences.swipeUpAction) {
                        detectVerticalDragGestures(
                            onDragStart = { dockSwipeUpAccum = 0f },
                            onVerticalDrag = { _, dragAmount ->
                                dockSwipeUpAccum += dragAmount
                                if (dockSwipeUpAccum < -52f) {
                                    dockSwipeUpAccum = 9999f
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    when (uiState.preferences.swipeUpAction) {
                                        SwipeUpAction.HOME_FAVORITES ->
                                            scope.launch { pagerState.animateScrollToPage(0) }
                                        SwipeUpAction.QUICK_SEARCH ->
                                            viewModel.openSearch()
                                        SwipeUpAction.ALL_APPS ->
                                            scope.launch { pagerState.animateScrollToPage(1) }
                                    }
                                }
                            },
                            onDragEnd = { dockSwipeUpAccum = 0f },
                            onDragCancel = { dockSwipeUpAccum = 0f }
                        )
                    }
                    .padding(horizontal = 6.dp, vertical = 5.dp)
                    .testTag("bottom_gesture_nav_pill"),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GestureNavTab(
                    icon = Icons.Rounded.Bolt,
                    label = stringResource(R.string.tab_favorites),
                    selected = pagerState.currentPage == 0,
                    compact = isCompactCover,
                    onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                    testTag = "nav_tab_favorites"
                )
                GestureNavTab(
                    icon = Icons.Rounded.Apps,
                    label = stringResource(R.string.tab_all_apps),
                    selected = pagerState.currentPage == 1,
                    compact = isCompactCover,
                    onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                    testTag = "nav_tab_all_apps"
                )
                GestureNavTab(
                    icon = Icons.Rounded.Tune,
                    label = stringResource(R.string.tab_settings),
                    selected = pagerState.currentPage == 2,
                    compact = isCompactCover,
                    onClick = { scope.launch { pagerState.animateScrollToPage(2) } },
                    testTag = "nav_tab_settings"
                )
            }
        }

        // Transient status toast pill
        AnimatedVisibility(
            visible = uiState.statusMessage != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .then(if (!isInsidePreviewFrame) Modifier.navigationBarsPadding() else Modifier)
                .padding(bottom = 76.dp, start = 16.dp, end = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = uiState.statusMessage ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Pull-down / Search Overlay
        AnimatedVisibility(
            visible = uiState.isSearchOpen,
            enter = fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                slideInVertically(spring(stiffness = Spring.StiffnessMedium)) { -it / 6 },
            exit = fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
                slideOutVertically(spring(stiffness = Spring.StiffnessMedium)) { -it / 6 }
        ) {
            QuickSearchOverlay(
                query = uiState.searchQuery,
                results = uiState.searchResults,
                preferences = uiState.preferences,
                iconCache = viewModel.iconCache,
                isInsidePreviewFrame = isInsidePreviewFrame,
                onQueryChange = viewModel::updateSearchQuery,
                onLaunchApp = onLaunchApp,
                onLongPressApp = viewModel::selectAppForActions,
                onClose = viewModel::closeSearch
            )
        }
    }
}

@Composable
private fun GestureNavTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    Color.Transparent
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 12.dp else 16.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.size(19.dp)
        )
        if (selected || !compact) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
