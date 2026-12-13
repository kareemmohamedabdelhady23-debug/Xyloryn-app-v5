package com.xyloryn.owner.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class XylorynBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = context.getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)
            if (prefs.getBoolean("web_sync_enabled", true)) {
                XylorynMessageService.start(context)
            }
        }
    }
}
