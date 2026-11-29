package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

/**
 * Lightweight Cover Screen AppWidget for OPPO Find N3 Flip (Android 14-17).
 * Uses FLAG_IMMUTABLE PendingIntents and zero background services to prevent crashes.
 */
class FlipDeckWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            runCatching {
                val views = RemoteViews(context.packageName, R.layout.widget_flipdeck)

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val openPendingIntent = PendingIntent.getActivity(
                    context,
                    appWidgetId * 10 + 1,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val searchIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(MainActivity.EXTRA_OPEN_SEARCH, true)
                }
                val searchPendingIntent = PendingIntent.getActivity(
                    context,
                    appWidgetId * 10 + 2,
                    searchIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                views.setOnClickPendingIntent(R.id.widget_root, openPendingIntent)
                views.setOnClickPendingIntent(R.id.widget_btn_open, openPendingIntent)
                views.setOnClickPendingIntent(R.id.widget_btn_search, searchPendingIntent)

                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}
