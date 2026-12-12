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

class XylorynWidgetProvider : AppWidgetProvider() {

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
            val ids = manager.getAppWidgetIds(ComponentName(context, XylorynWidgetProvider::class.java))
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
            val fuel = prefs.getInt("widget_fuel", 78)
            val range = prefs.getInt("widget_range", 490)
            val battery = prefs.getInt("widget_battery", 96)

            val views = RemoteViews(context.packageName, R.layout.xyloryn_widget)
            views.setTextViewText(
                R.id.widget_lock_status,
                if (locked) "Locked • Demo" else "Unlocked • Demo"
            )
            views.setTextViewText(
                R.id.widget_telemetry,
                "Fuel $fuel% ($range km)  •  Battery $battery%"
            )

            val launchIntent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}
