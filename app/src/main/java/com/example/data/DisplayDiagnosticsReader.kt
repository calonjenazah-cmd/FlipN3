package com.example.data

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display

object DisplayDiagnosticsReader {

    fun read(context: Context, installedAppCount: Int, lastLaunchNote: String? = null): DisplayDiagnostics {
        val activeDisplayId = SafeAppLauncher.resolveActiveDisplayId(context)
        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val displayCount = runCatching { displayManager?.displays?.size ?: 1 }.getOrDefault(1)

        val dm = context.resources.displayMetrics
        val widthPx = dm.widthPixels
        val heightPx = dm.heightPixels
        val densityDpi = dm.densityDpi
        val widthDp = if (dm.density > 0f) widthPx / dm.density else 360f

        // OPPO Find N3 Flip cover display is ~382x720px (narrow vertical 3.26" display)
        // or carries a non-default Display ID when rendered externally.
        val isLikelyCover = activeDisplayId != Display.DEFAULT_DISPLAY ||
            (widthPx in 240..540 && heightPx <= 960) ||
            widthDp < 340f

        return DisplayDiagnostics(
            androidRelease = Build.VERSION.RELEASE ?: "Unknown",
            sdkInt = Build.VERSION.SDK_INT,
            deviceModel = Build.MODEL ?: "Android",
            manufacturer = Build.MANUFACTURER ?: "OEM",
            activeDisplayId = activeDisplayId,
            displayCount = displayCount,
            widthPx = widthPx,
            heightPx = heightPx,
            densityDpi = densityDpi,
            isLikelyCoverDisplay = isLikelyCover,
            installedAppCount = installedAppCount,
            lastLaunchNote = lastLaunchNote
        )
    }
}
