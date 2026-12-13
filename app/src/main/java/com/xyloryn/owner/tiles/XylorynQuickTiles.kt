package com.xyloryn.owner.tiles

import android.content.Context
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi
import com.xyloryn.owner.notifications.XylorynWebRemote
import com.xyloryn.owner.widget.XylorynPhotoWidgetProvider
import com.xyloryn.owner.widget.XylorynWidgetProvider

@RequiresApi(Build.VERSION_CODES.N)
class XylorynLockTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        syncTile()
    }

    override fun onClick() {
        super.onClick()
        val prefs = getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)
        val nextLocked = !prefs.getBoolean("widget_locked", true)
        prefs.edit().putBoolean("widget_locked", nextLocked).apply()
        val remoteEnabled = prefs.getBoolean("web_remote_enabled", true)
        val pairCode = prefs.getString("remote_pairing_code", "XYL-8492") ?: "XYL-8492"
        XylorynWebRemote.sendCommand(
            enabled = remoteEnabled,
            pairCode = pairCode,
            cmd = if (nextLocked) "LOCK" else "UNLOCK"
        )
        XylorynWidgetProvider.updateAllWidgets(this)
        XylorynPhotoWidgetProvider.updateAllWidgets(this)
        syncTile()
    }

    private fun syncTile() {
        val prefs = getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)
        val locked = prefs.getBoolean("widget_locked", true)
        qsTile?.apply {
            state = if (locked) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = if (locked) "XYLORYN Locked" else "XYLORYN Unlocked"
            updateTile()
        }
    }
}

@RequiresApi(Build.VERSION_CODES.N)
class XylorynEngineTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        syncTile()
    }

    override fun onClick() {
        super.onClick()
        val prefs = getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)
        val nextEngine = !prefs.getBoolean("widget_engine", false)
        prefs.edit().putBoolean("widget_engine", nextEngine).apply()
        val remoteEnabled = prefs.getBoolean("web_remote_enabled", true)
        val pairCode = prefs.getString("remote_pairing_code", "XYL-8492") ?: "XYL-8492"
        XylorynWebRemote.sendCommand(
            enabled = remoteEnabled,
            pairCode = pairCode,
            cmd = if (nextEngine) "START_ENGINE" else "STOP_ENGINE"
        )
        XylorynWidgetProvider.updateAllWidgets(this)
        XylorynPhotoWidgetProvider.updateAllWidgets(this)
        syncTile()
    }

    private fun syncTile() {
        val prefs = getSharedPreferences("xyloryn_v5_prefs", Context.MODE_PRIVATE)
        val running = prefs.getBoolean("widget_engine", false)
        qsTile?.apply {
            state = if (running) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = if (running) "Engine ON" else "Start Engine"
            updateTile()
        }
    }
}
