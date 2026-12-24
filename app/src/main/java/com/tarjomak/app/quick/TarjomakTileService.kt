package com.tarjomak.app.quick

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.TileService
import com.tarjomak.app.R
import com.tarjomak.app.capture.MediaAccessLevel
import com.tarjomak.app.capture.MediaPermissionPolicy
import com.tarjomak.app.capture.ScreenshotWatchService
import com.tarjomak.app.data.SettingsStore

class TarjomakTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        super.onClick()
        val prefs = SettingsStore(this)
        if (prefs.suggestionEnabled && ScreenshotWatchService.running) {
            prefs.suggestionEnabled = false
            ScreenshotWatchService.stop(this)
            updateTile()
            return
        }
        if (MediaPermissionPolicy.currentLevel(this) == MediaAccessLevel.FULL) {
            prefs.suggestionEnabled = true
            ScreenshotWatchService.start(this)
            updateTile()
            return
        }
        val intent = QuickActionRouter.intent(this, AppCommand.TRANSLATE_TEXT)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pending = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            startActivityAndCollapse(pending)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val active = SettingsStore(this).suggestionEnabled && ScreenshotWatchService.running
        tile.label = getString(R.string.quick_tile_label)
        tile.state = if (active) {
            android.service.quicksettings.Tile.STATE_ACTIVE
        } else {
            android.service.quicksettings.Tile.STATE_INACTIVE
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.contentDescription = getString(R.string.quick_tile_description)
        }
        tile.updateTile()
    }
}
