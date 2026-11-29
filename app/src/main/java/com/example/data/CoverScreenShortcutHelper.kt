package com.example.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.service.FlipDeckTileService

/**
 * Helper for OPPO Find N3 Flip Cover Screen access triggers that bypass ColorOS's
 * proprietary Mini Apps / Cover Widget whitelist without root:
 * 1) Quick Settings Tile (swipe down on Cover Screen -> tap FlipDeck)
 * 2) Silent Pinned Notification Shortcut (swipe up on Cover Screen -> tap FlipDeck)
 */
object CoverScreenShortcutHelper {

    private const val CHANNEL_ID = "flipdeck_cover_shortcut"
    private const val NOTIFICATION_ID = 4109
    private const val REQ_OPEN_MAIN = 4110
    private const val REQ_OPEN_SEARCH = 4111

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun requestAddQuickTile(
        context: Context,
        onResultMessage: (String) -> Unit
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val statusBarManager = context.getSystemService(StatusBarManager::class.java)
            if (statusBarManager == null) {
                onResultMessage("Tambahkan ubin 'FlipDeck' secara manual lewat Edit Pengaturan Cepat.")
                return
            }
            runCatching {
                statusBarManager.requestAddTileService(
                    ComponentName(context, FlipDeckTileService::class.java),
                    "FlipDeck",
                    Icon.createWithResource(context, R.drawable.ic_tile_flipdeck),
                    context.mainExecutor
                ) { resultCode ->
                    val message = when (resultCode) {
                        StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ->
                            "Ubin FlipDeck berhasil ditambahkan! Usap ke bawah di Cover Screen untuk membukanya."
                        StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED ->
                            "Ubin FlipDeck sudah aktif di Pengaturan Cepat."
                        StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED ->
                            "Penambahan ubin dibatalkan."
                        else ->
                            "Silakan tambahkan ubin 'FlipDeck' lewat Edit Pengaturan Cepat."
                    }
                    onResultMessage(message)
                }
            }.onFailure {
                onResultMessage("Tambahkan ubin 'FlipDeck' manual lewat tombol Edit di Pengaturan Cepat.")
            }
        } else {
            onResultMessage("Usap panel Pengaturan Cepat > Edit > seret ubin 'FlipDeck' ke atas.")
        }
    }

    fun postCoverShortcutNotification(context: Context): Boolean {
        if (!hasNotificationPermission(context)) return false

        return runCatching {
            ensureNotificationChannel(context)

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val openPendingIntent = PendingIntent.getActivity(
                context,
                REQ_OPEN_MAIN,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val searchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(MainActivity.EXTRA_OPEN_SEARCH, true)
            }
            val searchPendingIntent = PendingIntent.getActivity(
                context,
                REQ_OPEN_SEARCH,
                searchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_tile_flipdeck)
                .setContentTitle("FlipDeck Cover Launcher")
                .setContentText("Ketuk untuk buka semua aplikasi di layar eksternal")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setAutoCancel(false)
                .setSilent(true)
                .setContentIntent(openPendingIntent)
                .addAction(
                    R.drawable.ic_tile_flipdeck,
                    "Cari Cepat",
                    searchPendingIntent
                )
                .build()

            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }

    fun cancelCoverShortcutNotification(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }
    }

    private fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pintasan Cover Screen",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Pintasan senyap untuk membuka FlipDeck langsung dari panel notifikasi Cover Screen"
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
                setSound(null, null)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            nm.createNotificationChannel(channel)
        }
    }
}
