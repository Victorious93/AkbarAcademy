package com.victorious.akbaracademy.alerts

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.victorious.akbaracademy.data.AppSettings
import com.victorious.akbaracademy.prayer.AlertPlanner
import com.victorious.akbaracademy.prayer.TimeName
import java.time.Instant
import java.time.ZonedDateTime

/**
 * Keeps exactly one alarm set: the next enabled prayer time. When it fires, the receiver shows the
 * notification and calls [reschedule] again, so the next day is always scheduled.
 */
object AlertScheduler {
    const val ACTION_ALARM = "com.victorious.akbaracademy.PRAYER_ALARM"
    const val EXTRA_NAME = "name"
    const val EXTRA_AT = "at"
    private const val REQUEST_CODE = 4101

    private fun pending(context: Context, name: TimeName?, atMillis: Long, flags: Int): PendingIntent? {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).setAction(ACTION_ALARM).apply {
            if (name != null) {
                putExtra(EXTRA_NAME, name.name)
                putExtra(EXTRA_AT, atMillis)
            }
        }
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags or PendingIntent.FLAG_IMMUTABLE)
    }

    fun cancel(context: Context) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        pending(context, null, 0, PendingIntent.FLAG_NO_CREATE)?.let {
            am.cancel(it)
            it.cancel()
        }
    }

    /** Sets the alarm for the next enabled time after [after]. Returns that time, or null if none is scheduled. */
    fun reschedule(
        context: Context,
        settings: AppSettings,
        after: ZonedDateTime = ZonedDateTime.now(),
    ): Pair<TimeName, ZonedDateTime>? {
        val app = context.applicationContext
        cancel(app)
        val lat = settings.latitude ?: return null
        val lon = settings.longitude ?: return null
        val next = AlertPlanner.next(lat, lon, settings.method, settings.school, settings.zone, settings.alertsEnabled, after)
            ?: return null
        val am = app.getSystemService(AlarmManager::class.java) ?: return null
        val at = next.second.toInstant().toEpochMilli()
        val pi = pending(app, next.first, at, PendingIntent.FLAG_UPDATE_CURRENT) ?: return null
        AlertChannel.create(app)
        if (AlertChannel.canScheduleExact(app)) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        } else {
            // Exact alarms not allowed: fall back to a normal alarm that can run a little late.
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
        return next
    }

    internal fun describe(at: Long): String = Instant.ofEpochMilli(at).toString()
}
