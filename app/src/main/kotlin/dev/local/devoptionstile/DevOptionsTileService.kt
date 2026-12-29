package dev.local.devoptionstile

import android.Manifest
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class DevOptionsTileService : TileService() {

    private var observerRegistered = false

    private val settingsObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            updateTile()
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
        if (!observerRegistered) {
            contentResolver.registerContentObserver(
                Settings.Global.getUriFor(DEVELOPMENT_SETTINGS_ENABLED),
                false,
                settingsObserver,
            )
            observerRegistered = true
        }
    }

    override fun onStopListening() {
        if (observerRegistered) {
            contentResolver.unregisterContentObserver(settingsObserver)
            observerRegistered = false
        }
        super.onStopListening()
    }

    override fun onClick() {
        super.onClick()
        if (qsTile == null) return
        if (!hasPermission()) {
            updateTile()
            return
        }
        // 잠긴 기기에서 타인이 USB 디버깅을 켜지 못하도록 잠금 해제 후 전환한다.
        if (isLocked) {
            unlockAndRun { toggle() }
        } else {
            toggle()
        }
    }

    private fun toggle() {
        if (qsTile == null) return
        if (!hasPermission()) {
            updateTile()
            return
        }
        val targetOn = !isDevOptionsEnabled()
        val toWrite = settingsToWrite(targetOn, Selection.load(this))
        try {
            for ((key, value) in toWrite) {
                Settings.Global.putString(contentResolver, key, value)
            }
        } catch (_: SecurityException) {
            // 평소에는 앞선 hasPermission() 확인을 통과하지만, 직전에 권한이 회수된 경우
            // 크래시 대신 타일을 '권한 필요' 상태로 갱신한다.
        }
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        tile.label = getString(R.string.tile_label)
        if (!hasPermission()) {
            tile.state = Tile.STATE_UNAVAILABLE
            tile.subtitle = getString(R.string.tile_state_no_permission)
        } else if (isDevOptionsEnabled()) {
            tile.state = Tile.STATE_ACTIVE
            tile.subtitle = getString(R.string.tile_state_on)
        } else {
            tile.state = Tile.STATE_INACTIVE
            tile.subtitle = getString(R.string.tile_state_off)
        }
        tile.updateTile()
    }

    private fun hasPermission(): Boolean =
        checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    private fun isDevOptionsEnabled(): Boolean =
        Settings.Global.getInt(contentResolver, DEVELOPMENT_SETTINGS_ENABLED, 0) != 0
}
