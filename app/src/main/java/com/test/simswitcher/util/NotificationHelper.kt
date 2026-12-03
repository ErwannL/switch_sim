package com.test.simswitch.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.test.simswitch.R

class NotificationHelper(private val context: Context) {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val switchingChannel = NotificationChannel(
                CHANNEL_SWITCHING,
                "SIM Switching",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notifications during SIM switching"
                setShowBadge(false)
            }

            val errorChannel = NotificationChannel(
                CHANNEL_ERROR,
                "SIM Switching Errors",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Error notifications for SIM switching"
                setShowBadge(true)
            }

            notificationManager.createNotificationChannel(switchingChannel)
            notificationManager.createNotificationChannel(errorChannel)
        }
    }

    fun showSwitchingNotification(targetMode: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_SWITCHING)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("SIM Switcher")
            .setContentText("Switching to: $targetMode...")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setProgress(0, 0, true)
            .setOngoing(true)
            .build()

        notificationManager.notify(Constants.NOTIFICATION_ID_SWITCHING, notification)
    }

    fun dismissSwitchingNotification() {
        notificationManager.cancel(Constants.NOTIFICATION_ID_SWITCHING)
    }

    fun showSuccessNotification(message: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_SWITCHING)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("SIM Switcher")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(Constants.NOTIFICATION_ID_SWITCHING, notification)
    }

    fun showErrorNotification(message: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ERROR)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("SIM Switcher - Error")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(Constants.NOTIFICATION_ID_ERROR, notification)
    }

    companion object {
        private const val CHANNEL_SWITCHING = "sim_switching_channel"
        private const val CHANNEL_ERROR = "sim_error_channel"
    }
}
