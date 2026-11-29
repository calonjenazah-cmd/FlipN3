package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.flipDeckDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "flipdeck_preferences"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val ICON_SIZE = stringPreferencesKey("icon_size")
        val SHOW_APP_LABELS = booleanPreferencesKey("show_app_labels")
        val AMOLED_TRUE_BLACK = booleanPreferencesKey("amoled_true_black")
        val LAUNCH_MODE = stringPreferencesKey("launch_mode")
        val SWIPE_DOWN_SEARCH = booleanPreferencesKey("swipe_down_search")
        val SWIPE_UP_ACTION = stringPreferencesKey("swipe_up_action")
        val COVER_PREVIEW_MODE = booleanPreferencesKey("cover_preview_mode")
        val LIST_VIEW_MODE = booleanPreferencesKey("list_view_mode")
        val COVER_NOTIFICATION_ENABLED = booleanPreferencesKey("cover_notification_enabled")
        val PINNED_PACKAGES = stringPreferencesKey("pinned_packages_ordered")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val RECENT_PACKAGES = stringPreferencesKey("recent_packages_ordered")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.flipDeckDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                emit(emptyPreferences())
            }
        }
        .map { prefs ->
            LauncherPreferences(
                gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 3).coerceIn(3, 5),
                iconSize = prefs[Keys.ICON_SIZE]?.let { name ->
                    IconSizeMode.entries.firstOrNull { it.name == name }
                } ?: IconSizeMode.BALANCED,
                showAppLabels = prefs[Keys.SHOW_APP_LABELS] ?: true,
                amoledTrueBlack = prefs[Keys.AMOLED_TRUE_BLACK] ?: true,
                launchMode = prefs[Keys.LAUNCH_MODE]?.let { name ->
                    LaunchMode.entries.firstOrNull { it.name == name }
                } ?: LaunchMode.COVER_AUTO,
                swipeDownSearch = prefs[Keys.SWIPE_DOWN_SEARCH] ?: true,
                swipeUpAction = prefs[Keys.SWIPE_UP_ACTION]?.let { name ->
                    SwipeUpAction.entries.firstOrNull { it.name == name }
                } ?: SwipeUpAction.QUICK_SEARCH,
                coverPreviewMode = prefs[Keys.COVER_PREVIEW_MODE] ?: false,
                listViewMode = prefs[Keys.LIST_VIEW_MODE] ?: false,
                coverNotificationEnabled = prefs[Keys.COVER_NOTIFICATION_ENABLED] ?: false,
                pinnedPackages = decodeOrderedList(prefs[Keys.PINNED_PACKAGES]),
                hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),
                recentPackages = decodeOrderedList(prefs[Keys.RECENT_PACKAGES])
            )
        }

    suspend fun setGridColumns(columns: Int) {
        context.flipDeckDataStore.edit { it[Keys.GRID_COLUMNS] = columns.coerceIn(3, 5) }
    }

    suspend fun setIconSize(size: IconSizeMode) {
        context.flipDeckDataStore.edit { it[Keys.ICON_SIZE] = size.name }
    }

    suspend fun setShowAppLabels(show: Boolean) {
        context.flipDeckDataStore.edit { it[Keys.SHOW_APP_LABELS] = show }
    }

    suspend fun setAmoledTrueBlack(enabled: Boolean) {
        context.flipDeckDataStore.edit { it[Keys.AMOLED_TRUE_BLACK] = enabled }
    }

    suspend fun setLaunchMode(mode: LaunchMode) {
        context.flipDeckDataStore.edit { it[Keys.LAUNCH_MODE] = mode.name }
    }

    suspend fun setSwipeDownSearch(enabled: Boolean) {
        context.flipDeckDataStore.edit { it[Keys.SWIPE_DOWN_SEARCH] = enabled }
    }

    suspend fun setSwipeUpAction(action: SwipeUpAction) {
        context.flipDeckDataStore.edit { it[Keys.SWIPE_UP_ACTION] = action.name }
    }

    suspend fun setCoverPreviewMode(enabled: Boolean) {
        context.flipDeckDataStore.edit { it[Keys.COVER_PREVIEW_MODE] = enabled }
    }

    suspend fun setListViewMode(enabled: Boolean) {
        context.flipDeckDataStore.edit { it[Keys.LIST_VIEW_MODE] = enabled }
    }

    suspend fun setCoverNotificationEnabled(enabled: Boolean) {
        context.flipDeckDataStore.edit { it[Keys.COVER_NOTIFICATION_ENABLED] = enabled }
    }

    suspend fun togglePinnedPackage(packageName: String) {
        context.flipDeckDataStore.edit { prefs ->
            val current = decodeOrderedList(prefs[Keys.PINNED_PACKAGES]).toMutableList()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.PINNED_PACKAGES] = encodeOrderedList(current)
        }
    }

    suspend fun movePinnedPackage(packageName: String, direction: Int) {
        context.flipDeckDataStore.edit { prefs ->
            val current = decodeOrderedList(prefs[Keys.PINNED_PACKAGES]).toMutableList()
            val idx = current.indexOf(packageName)
            if (idx != -1) {
                val target = (idx + direction).coerceIn(0, current.lastIndex)
                if (target != idx) {
                    val item = current.removeAt(idx)
                    current.add(target, item)
                    prefs[Keys.PINNED_PACKAGES] = encodeOrderedList(current)
                }
            }
        }
    }

    suspend fun setHiddenPackage(packageName: String, hidden: Boolean) {
        context.flipDeckDataStore.edit { prefs ->
            val current = (prefs[Keys.HIDDEN_PACKAGES] ?: emptySet()).toMutableSet()
            if (hidden) {
                current.add(packageName)
                val pinned = decodeOrderedList(prefs[Keys.PINNED_PACKAGES]).filterNot { it == packageName }
                prefs[Keys.PINNED_PACKAGES] = encodeOrderedList(pinned)
            } else {
                current.remove(packageName)
            }
            prefs[Keys.HIDDEN_PACKAGES] = current
        }
    }

    suspend fun recordRecentLaunch(packageName: String) {
        context.flipDeckDataStore.edit { prefs ->
            val current = decodeOrderedList(prefs[Keys.RECENT_PACKAGES]).toMutableList()
            current.remove(packageName)
            current.add(0, packageName)
            prefs[Keys.RECENT_PACKAGES] = encodeOrderedList(current.take(8))
        }
    }

    suspend fun clearRecents() {
        context.flipDeckDataStore.edit { prefs ->
            prefs[Keys.RECENT_PACKAGES] = ""
        }
    }

    private fun decodeOrderedList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split("|").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }

    private fun encodeOrderedList(list: List<String>): String {
        return list.distinct().joinToString("|")
    }
}
