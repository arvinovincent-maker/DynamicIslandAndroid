package id.vinzz.dynamicisland

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object IslandNotification {
    const val ID = 41
    private const val CHANNEL = "dynamic_island_service"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL, "Dynamic Island", NotificationManager.IMPORTANCE_LOW)
                    .apply { description = "Status layanan Dynamic Island yang sedang aktif." }
            )
        }
    }

    fun build(context: Context): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }
        return builder
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle("Dynamic Island aktif")
            .setContentText("Tekan OFF di aplikasi untuk menghentikan overlay.")
            .setOngoing(true)
            .build()
    }
}
