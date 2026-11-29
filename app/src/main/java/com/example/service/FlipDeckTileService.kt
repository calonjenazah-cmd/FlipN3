package com.example.service

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.MainActivity

/**
 * Quick Settings Tile that lets OPPO Find N3 Flip users open FlipDeck directly
 * on the external Cover Screen via swipe-down -> tap FlipDeck, bypassing ColorOS's
 * hardcoded Mini Apps & Cover Widget package whitelist.
 *
 * Uses API 34+ startActivityAndCollapse(PendingIntent) to stay 100% crash-free on Android 14-17.
 */
class FlipDeckTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        runCatching {
            qsTile?.apply {
                state = Tile.STATE_ACTIVE
                label = "FlipDeck"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    subtitle = "Cover Launcher"
                }
                updateTile()
            }
        }
    }

    override fun onClick() {
        super.onClick()
        val launchAction = Runnable {
            runCatching {
                val intent = Intent(this, MainActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                    )
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    val pendingIntent = PendingIntent.getActivity(
                        this,
                        REQ_CODE_TILE_LAUNCH,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    startActivityAndCollapse(pendingIntent)
                } else {
                    @Suppress("DEPRECATION")
                    startActivityAndCollapse(intent)
                }
            }
        }

        if (isLocked) {
            unlockAndRun(launchAction)
        } else {
            launchAction.run()
        }
    }

    companion object {
        private const val REQ_CODE_TILE_LAUNCH = 7301
    }
}
