package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppEntry
import com.example.data.AppIconCache
import com.example.data.CoverScreenShortcutHelper
import com.example.data.DisplayDiagnostics
import com.example.data.DisplayDiagnosticsReader
import com.example.data.IconSizeMode
import com.example.data.InstalledAppsRepository
import com.example.data.LaunchMode
import com.example.data.LaunchResult
import com.example.data.LauncherPreferences
import com.example.data.PreferencesRepository
import com.example.data.SafeAppLauncher
import com.example.data.SwipeUpAction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

@Immutable
data class LauncherUiState(
    val isLoading: Boolean = true,
    val allApps: List<AppEntry> = emptyList(),
    val visibleApps: List<AppEntry> = emptyList(),
    val favoriteApps: List<AppEntry> = emptyList(),
    val recentApps: List<AppEntry> = emptyList(),
    val hiddenApps: List<AppEntry> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<AppEntry> = emptyList(),
    val isSearchOpen: Boolean = false,
    val selectedAppForActions: AppEntry? = null,
    val preferences: LauncherPreferences = LauncherPreferences(),
    val diagnostics: DisplayDiagnostics = DisplayDiagnostics(),
    val statusMessage: String? = null
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appsRepository = InstalledAppsRepository(application)
    private val preferencesRepository = PreferencesRepository(application)
    val iconCache = AppIconCache(application)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    init {
        observePreferences()
        refreshInstalledApps()
        observePackageUpdates()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collectLatest { prefs ->
                if (prefs.coverNotificationEnabled) {
                    CoverScreenShortcutHelper.postCoverShortcutNotification(getApplication())
                }
                _uiState.update { current ->
                    recomputeDerivedLists(current.copy(preferences = prefs))
                }
            }
        }
    }

    private fun observePackageUpdates() {
        viewModelScope.launch {
            appsRepository.observePackageChanges().collectLatest {
                iconCache.clear()
                refreshInstalledApps()
            }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.allApps.isEmpty()) }
            val loaded = appsRepository.loadLaunchableApps()
            val diag = DisplayDiagnosticsReader.read(
                context = getApplication(),
                installedAppCount = loaded.size,
                lastLaunchNote = _uiState.value.diagnostics.lastLaunchNote
            )
            _uiState.update { current ->
                recomputeDerivedLists(
                    current.copy(
                        isLoading = false,
                        allApps = loaded,
                        diagnostics = diag
                    )
                )
            }
        }
    }

    fun refreshDiagnostics(activityContext: Context) {
        val diag = DisplayDiagnosticsReader.read(
            context = activityContext,
            installedAppCount = _uiState.value.allApps.size,
            lastLaunchNote = _uiState.value.diagnostics.lastLaunchNote
        )
        _uiState.update { it.copy(diagnostics = diag) }
    }

    fun launchApp(
        activityContext: Context,
        entry: AppEntry,
        overrideMode: LaunchMode? = null
    ) {
        val mode = overrideMode ?: _uiState.value.preferences.launchMode
        val result = SafeAppLauncher.launchApp(activityContext, entry, mode)
        when (result) {
            is LaunchResult.Success -> {
                viewModelScope.launch {
                    preferencesRepository.recordRecentLaunch(entry.packageName)
                }
                _uiState.update { state ->
                    state.copy(
                        isSearchOpen = false,
                        searchQuery = "",
                        selectedAppForActions = null,
                        diagnostics = state.diagnostics.copy(
                            lastLaunchNote = "${entry.label} • ${result.strategyLabel}"
                        )
                    )
                }
            }
            is LaunchResult.Failure -> {
                _uiState.update { state ->
                    state.copy(
                        selectedAppForActions = null,
                        statusMessage = result.reason,
                        diagnostics = state.diagnostics.copy(
                            lastLaunchNote = "Gagal: ${entry.label}"
                        )
                    )
                }
            }
        }
    }

    fun openAppInfo(activityContext: Context, entry: AppEntry) {
        val ok = SafeAppLauncher.openAppInfo(activityContext, entry.packageName)
        _uiState.update {
            it.copy(
                selectedAppForActions = null,
                statusMessage = if (ok) null else "Tidak dapat membuka info aplikasi"
            )
        }
    }

    fun openDisplaySettings(activityContext: Context) {
        val ok = SafeAppLauncher.openDisplaySettings(activityContext)
        if (!ok) {
            _uiState.update { it.copy(statusMessage = "Buka Pengaturan > Fitur lipat secara manual") }
        }
    }

    fun openSearch() {
        _uiState.update { state ->
            recomputeDerivedLists(state.copy(isSearchOpen = true, searchQuery = ""))
        }
    }

    fun closeSearch() {
        _uiState.update { state ->
            recomputeDerivedLists(state.copy(isSearchOpen = false, searchQuery = ""))
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { state ->
            recomputeDerivedLists(state.copy(searchQuery = query))
        }
    }

    fun selectAppForActions(entry: AppEntry?) {
        _uiState.update { it.copy(selectedAppForActions = entry) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun togglePin(packageName: String) {
        val wasPinned = _uiState.value.preferences.pinnedPackages.contains(packageName)
        viewModelScope.launch {
            preferencesRepository.togglePinnedPackage(packageName)
        }
        _uiState.update {
            it.copy(
                selectedAppForActions = null,
                statusMessage = if (wasPinned) "Dilepas dari Cepat" else "Disematkan ke Cepat"
            )
        }
    }

    fun movePinned(packageName: String, direction: Int) {
        viewModelScope.launch {
            preferencesRepository.movePinnedPackage(packageName, direction)
        }
    }

    fun setAppHidden(packageName: String, hidden: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setHiddenPackage(packageName, hidden)
        }
        _uiState.update {
            it.copy(
                selectedAppForActions = null,
                statusMessage = if (hidden) "Aplikasi disembunyikan" else "Aplikasi ditampilkan kembali"
            )
        }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch { preferencesRepository.setGridColumns(columns) }
    }

    fun setIconSize(size: IconSizeMode) {
        viewModelScope.launch { preferencesRepository.setIconSize(size) }
    }

    fun setShowAppLabels(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowAppLabels(show) }
    }

    fun setAmoledTrueBlack(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAmoledTrueBlack(enabled) }
    }

    fun setLaunchMode(mode: LaunchMode) {
        viewModelScope.launch { preferencesRepository.setLaunchMode(mode) }
    }

    fun setSwipeDownSearch(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSwipeDownSearch(enabled) }
    }

    fun setSwipeUpAction(action: SwipeUpAction) {
        viewModelScope.launch { preferencesRepository.setSwipeUpAction(action) }
    }

    fun setCoverPreviewMode(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setCoverPreviewMode(enabled) }
    }

    fun setListViewMode(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setListViewMode(enabled) }
    }

    fun requestAddQuickTile(activityContext: Context) {
        CoverScreenShortcutHelper.requestAddQuickTile(activityContext) { msg ->
            _uiState.update { it.copy(statusMessage = msg) }
        }
    }

    fun setCoverNotificationEnabled(enabled: Boolean) {
        val appContext = getApplication<Application>()
        if (enabled) {
            val posted = CoverScreenShortcutHelper.postCoverShortcutNotification(appContext)
            if (posted) {
                viewModelScope.launch { preferencesRepository.setCoverNotificationEnabled(true) }
                _uiState.update {
                    it.copy(statusMessage = "Pintasan aktif! Usap ke atas di Cover Screen lalu ketuk FlipDeck.")
                }
            } else {
                _uiState.update {
                    it.copy(statusMessage = "Izin notifikasi diperlukan untuk pintasan Cover Screen.")
                }
            }
        } else {
            CoverScreenShortcutHelper.cancelCoverShortcutNotification(appContext)
            viewModelScope.launch { preferencesRepository.setCoverNotificationEnabled(false) }
            _uiState.update {
                it.copy(statusMessage = "Pintasan notifikasi Cover Screen dimatikan.")
            }
        }
    }

    fun showStatusMessage(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    fun clearRecents() {
        viewModelScope.launch { preferencesRepository.clearRecents() }
        _uiState.update { it.copy(statusMessage = "Riwayat terbaru dibersihkan") }
    }

    private fun recomputeDerivedLists(state: LauncherUiState): LauncherUiState {
        val byPackage = LinkedHashMap<String, AppEntry>(state.allApps.size)
        for (app in state.allApps) {
            if (!byPackage.containsKey(app.packageName)) {
                byPackage[app.packageName] = app
            }
        }

        val hiddenSet = state.preferences.hiddenPackages
        val visible = state.allApps.filterNot { it.packageName in hiddenSet }
        val hidden = state.allApps.filter { it.packageName in hiddenSet }

        val favorites = state.preferences.pinnedPackages.mapNotNull { pkg ->
            byPackage[pkg]?.takeIf { pkg !in hiddenSet }
        }

        val recents = state.preferences.recentPackages.mapNotNull { pkg ->
            byPackage[pkg]?.takeIf { pkg !in hiddenSet }
        }

        val trimmedQuery = state.searchQuery.trim().lowercase(Locale.ROOT)
        val searchMatches = if (trimmedQuery.isEmpty()) {
            val prioritized = (recents + favorites).distinctBy { it.componentKey }
            if (prioritized.size >= 8) prioritized.take(12)
            else (prioritized + visible).distinctBy { it.componentKey }.take(12)
        } else {
            val startsWith = ArrayList<AppEntry>()
            val contains = ArrayList<AppEntry>()
            val pkgMatches = ArrayList<AppEntry>()
            for (app in visible) {
                when {
                    app.normalizedLabel.startsWith(trimmedQuery) -> startsWith.add(app)
                    app.normalizedLabel.contains(trimmedQuery) -> contains.add(app)
                    app.packageName.lowercase(Locale.ROOT).contains(trimmedQuery) -> pkgMatches.add(app)
                }
            }
            startsWith + contains + pkgMatches
        }

        return state.copy(
            visibleApps = visible,
            favoriteApps = favorites,
            recentApps = recents,
            hiddenApps = hidden,
            searchResults = searchMatches
        )
    }

    override fun onCleared() {
        super.onCleared()
        iconCache.clear()
    }
}
