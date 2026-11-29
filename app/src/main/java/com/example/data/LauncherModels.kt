package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val normalizedLabel: String,
    val firstLetter: Char,
    val isSystemApp: Boolean
) {
    val componentKey: String
        get() = "$packageName/$activityName"
}

enum class LaunchMode(val title: String, val subtitle: String) {
    COVER_AUTO(
        title = "Otomatis Cover Screen",
        subtitle = "Kunci Display ID layar aktif dengan fallback anti-crash Android 17"
    ),
    FULLSCREEN_DIRECT(
        title = "Layar Penuh Langsung",
        subtitle = "Buka langsung tanpa override display untuk aplikasi sensitif"
    ),
    MULTI_TASK_FORCE(
        title = "Multi-Task Paksa",
        subtitle = "Paksa instance baru di layar eksternal bila aplikasi pindah layar"
    )
}

enum class IconSizeMode(val title: String, val iconDp: Int) {
    COMPACT("Ringkas", 44),
    BALANCED("Normal", 52),
    LARGE("Besar", 60)
}

enum class SwipeUpAction(val title: String) {
    HOME_FAVORITES("Ke Cepat"),
    QUICK_SEARCH("Cari Cepat"),
    ALL_APPS("Semua App")
}

@Immutable
data class LauncherPreferences(
    val gridColumns: Int = 3,
    val iconSize: IconSizeMode = IconSizeMode.BALANCED,
    val showAppLabels: Boolean = true,
    val amoledTrueBlack: Boolean = true,
    val launchMode: LaunchMode = LaunchMode.COVER_AUTO,
    val swipeDownSearch: Boolean = true,
    val swipeUpAction: SwipeUpAction = SwipeUpAction.QUICK_SEARCH,
    val coverPreviewMode: Boolean = false,
    val listViewMode: Boolean = false,
    val coverNotificationEnabled: Boolean = false,
    val pinnedPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val recentPackages: List<String> = emptyList()
)

@Immutable
data class DisplayDiagnostics(
    val androidRelease: String = "",
    val sdkInt: Int = 0,
    val deviceModel: String = "",
    val manufacturer: String = "",
    val activeDisplayId: Int = 0,
    val displayCount: Int = 1,
    val widthPx: Int = 0,
    val heightPx: Int = 0,
    val densityDpi: Int = 0,
    val isLikelyCoverDisplay: Boolean = false,
    val installedAppCount: Int = 0,
    val lastLaunchNote: String? = null
)

sealed interface LaunchResult {
    data class Success(val strategyLabel: String) : LaunchResult
    data class Failure(val reason: String) : LaunchResult
}
