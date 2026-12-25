package id.vinzz.dynamicisland

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.content.ContextCompat

class IslandTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        qsTile?.state = if (IslandPrefs.isEnabled(this)) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        qsTile?.updateTile()
    }

    override fun onClick() {
        super.onClick()
        if (IslandPrefs.isEnabled(this)) {
            stopService(Intent(this, IslandService::class.java))
            IslandPrefs.setEnabled(this, false)
        } else if (android.provider.Settings.canDrawOverlays(this)) {
            IslandPrefs.setEnabled(this, true)
            ContextCompat.startForegroundService(this, Intent(this, IslandService::class.java))
        } else {
            // Izin overlay harus diberikan dari aplikasi utama terlebih dahulu.
            startActivityAndCollapse(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        qsTile?.state = if (IslandPrefs.isEnabled(this)) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        qsTile?.updateTile()
    }
}
