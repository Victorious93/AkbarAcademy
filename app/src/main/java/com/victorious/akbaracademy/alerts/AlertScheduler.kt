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

/** Independent alarms keep late advance notifications from displacing on-time alerts. */
object AlertScheduler {
    const val ACTION_ALARM = "com.victorious.akbaracademy.PRAYER_ALARM"
    const val EXTRA_NAME = "name"
    const val EXTRA_AT = "at"
    const val EXTRA_LEAD = "minutes_before"
    private const val REQUEST_CODE = 4101

    private fun pending(context: Context, name: TimeName?, atMillis: Long, flags: Int, lead: Int = 0): PendingIntent? {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).setAction(ACTION_ALARM).apply {
            if (name != null) {
                putExtra(EXTRA_LEAD, lead)
                putExtra(EXTRA_NAME, name.name)
                putExtra(EXTRA_AT, atMillis)
            }
        }
        return PendingIntent.getBroadcast(context, if (lead > 0) 4102 else REQUEST_CODE, intent, flags or PendingIntent.FLAG_IMMUTABLE)
    }

    fun cancel(context: Context) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        cancelSlot(context, am, 0)
        cancelSlot(context, am, 1)
    }

    private fun cancelSlot(context: Context, am: AlarmManager, lead: Int) {
        pending(context, null, 0, PendingIntent.FLAG_NO_CREATE, lead)?.let {
            am.cancel(it)
            it.cancel()
        }
    }

    @Synchronized
    fun scheduleAdvance(context: Context, settings: AppSettings, after: ZonedDateTime) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        cancelSlot(context, am, 1)
        val next = AlertPlanner.advance(settings.latitude ?: return, settings.longitude ?: return,
            settings.method, settings.school, settings.zone, settings.alertsEnabled, after, settings.advanceMinutes) ?: return
        val at = next.second.toInstant().toEpochMilli()
        val pi = pending(context, next.first, at, PendingIntent.FLAG_UPDATE_CURRENT, settings.advanceMinutes) ?: return
        // Reserve the while-idle alarm quota for the prayer itself.
        if (AlertChannel.canScheduleExact(context)) {
            try {
                am.setExact(AlarmManager.RTC_WAKEUP, at, pi)
                return
            } catch (_: SecurityException) { /* Permission changed during scheduling. */ }
        }
        am.set(AlarmManager.RTC_WAKEUP, at, pi)
    }

    /** Sets the alarm for the next enabled time after [after]. Returns that time, or null if none is scheduled. */
    @Synchronized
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
            try {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            } catch (_: SecurityException) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            }
        } else {
            // Exact alarms not allowed: fall back to a normal alarm that can run a little late.
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
        scheduleAdvance(app, settings, after)
        return next
    }

    internal fun describe(at: Long): String = Instant.ofEpochMilli(at).toString()
}
