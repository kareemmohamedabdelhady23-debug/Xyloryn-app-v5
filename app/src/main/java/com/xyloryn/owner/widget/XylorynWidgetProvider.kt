package com.xyloryn.owner.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.xyloryn.owner.MainActivity
import com.xyloryn.owner.R

class XylorynWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE_LOCK) {
            val prefs = context.getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)
            val currentLocked = prefs.getBoolean("widget_locked", true)
            prefs.edit().putBoolean("widget_locked", !currentLocked).apply()
            updateAllWidgets(context)
        }
    }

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
        const val ACTION_TOGGLE_LOCK = "com.xyloryn.owner.widget.ACTION_TOGGLE_LOCK"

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
            val boost = prefs.getString("widget_boost", "1.2 BAR") ?: "1.2 BAR"

            val views = RemoteViews(context.packageName, R.layout.xyloryn_widget)
            views.setTextViewText(
                R.id.widget_lock_status,
                if (locked) "● CONNECTED • LOCKED" else "● CONNECTED • UNLOCKED"
            )
            views.setTextColor(
                R.id.widget_lock_status,
                if (locked) Color.parseColor("#10B981") else Color.parseColor("#E6C875")
            )
            views.setTextViewText(
                R.id.widget_lock_btn,
                if (locked) "UNLOCK" else "LOCK"
            )
            views.setTextViewText(R.id.widget_fuel_val, "$fuel%")
            views.setTextViewText(R.id.widget_range_val, "$range km")
            views.setTextViewText(R.id.widget_boost_val, boost)

            // Tap widget card to open app
            val launchIntent = Intent(context, MainActivity::class.java)
            val launchPending = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, launchPending)

            // Quick lock/unlock action right from Home Screen
            val lockIntent = Intent(context, XylorynWidgetProvider::class.java).apply {
                action = ACTION_TOGGLE_LOCK
            }
            val lockPending = PendingIntent.getBroadcast(
                context,
                1,
                lockIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_lock_btn, lockPending)

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}
