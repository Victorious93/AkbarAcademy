package com.victorious.akbaracademy.alerts

import com.victorious.akbaracademy.prayer.TimeName
import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Notification channel and permission checks for adhan alerts. */
object AlertChannel {
    const val ID = "adhan_alerts"

    fun idFor(prayer: TimeName?) = if (prayer == null) ID else "prayer_${prayer.name.lowercase()}"

    fun create(context: Context, prayer: TimeName? = null) {
        val id = idFor(prayer)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(id) != null) return
        val channel = NotificationChannel(id, prayer?.let { "${it.english} reminders" } ?: "Prayer time alerts", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "A notification at each prayer time you turn on in Settings."
            // The phone's own notification sound. No adhan recording is bundled with the app.
            setSound(
                Settings.System.DEFAULT_NOTIFICATION_URI,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            enableVibration(true)
        }
        nm.createNotificationChannel(channel)
    }

    /** True when the app may show notifications (permission on Android 13+, and not switched off in system settings). */
    fun notificationsAllowed(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return false
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    /** True when exact alarms are allowed (always before Android 12). */
    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 31) return true
        return context.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() == true
    }
}
