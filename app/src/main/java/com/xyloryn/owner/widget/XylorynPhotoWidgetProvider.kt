package com.xyloryn.owner.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.xyloryn.owner.MainActivity
import com.xyloryn.owner.R

class XylorynPhotoWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, XylorynPhotoWidgetProvider::class.java))
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        private fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)
            val locked = prefs.getBoolean("widget_locked", true)
            val engine = prefs.getBoolean("widget_engine", false)
            val sentry = prefs.getBoolean("widget_sentry", false)
            val fuel = prefs.getInt("widget_fuel", 78)
            val battery = prefs.getInt("widget_battery", 96)

            val views = RemoteViews(context.packageName, R.layout.xyloryn_photo_widget)
            val lockText = if (locked) "LOCKED" else "UNLOCKED"
            val engText = if (engine) "ENGINE ON" else "STANDBY"
            val sentryTag = if (sentry) " • SENTRY" else ""
            views.setTextViewText(R.id.photo_widget_status, "$lockText • $engText$sentryTag")
            views.setTextViewText(R.id.photo_widget_telemetry, "Fuel $fuel%  •  Battery $battery%")

            val launchIntent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                101,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.photo_widget_root, pendingIntent)

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}
