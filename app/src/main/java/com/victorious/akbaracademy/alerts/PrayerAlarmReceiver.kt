package com.victorious.akbaracademy.alerts

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.victorious.akbaracademy.MainActivity
import com.victorious.akbaracademy.R
import com.victorious.akbaracademy.data.SettingsRepository
import com.victorious.akbaracademy.prayer.TimeName
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Fires at the prayer time: shows the notification, then sets the next alarm. */
class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AlertScheduler.ACTION_ALARM) return
        val name = intent.getStringExtra(AlertScheduler.EXTRA_NAME)?.let { n -> TimeName.entries.firstOrNull { it.name == n } }
        val scheduledAt = intent.getLongExtra(AlertScheduler.EXTRA_AT, 0L)
        val app = context.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val settings = SettingsRepository(app).settings.first()
                val lead = intent.getIntExtra(AlertScheduler.EXTRA_LEAD, 0)
                if (lead > 0) {
                    val now = System.currentTimeMillis()
                    AlertScheduler.scheduleAdvance(app, settings, ZonedDateTime.ofInstant(
                        Instant.ofEpochMilli(maxOf(now, scheduledAt)), settings.zone))
                    val prayerAt = scheduledAt + lead * 60_000L
                    if (name != null && name.isPrayer && name in settings.alertsEnabled &&
                        lead == settings.advanceMinutes && now in scheduledAt until prayerAt) {
                        show(app, name, scheduledAt, settings.zone, name in settings.customChannels, prayerAt)
                    }
                    return@launch
                }
                val lateMs = System.currentTimeMillis() - scheduledAt
                // Skip a stale alert (for example the phone was off). The next one is still scheduled.
                if (name != null && name in settings.alertsEnabled && lateMs in -60_000L..STALE_MS) {
                    show(app, name, scheduledAt, settings.zone, name in settings.customChannels)
                }
                val base = maxOf(System.currentTimeMillis(), scheduledAt) + 1_000L
                AlertScheduler.reschedule(app, settings, ZonedDateTime.ofInstant(Instant.ofEpochMilli(base), ZoneId.systemDefault()))
            } finally {
                pending.finish()
            }
        }
    }

    private fun show(context: Context, name: TimeName, atMillis: Long, zone: ZoneId, custom: Boolean, prayerAt: Long? = null) {
        if (!AlertChannel.notificationsAllowed(context)) return
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val channelPrayer = name.takeIf { custom }
        AlertChannel.create(context, channelPrayer)
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val text = if (prayerAt != null) {
            val time = Instant.ofEpochMilli(prayerAt).atZone(zone).toLocalTime().withSecond(0).withNano(0)
            "${name.english} begins at $time."
        } else if (name.isPrayer) "It is time for ${name.english} prayer." else "Sunrise. The time for Fajr has ended."
        val n = NotificationCompat.Builder(context, AlertChannel.idFor(channelPrayer))
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setColor(0xFF00FF9C.toInt())
            .setContentTitle(if (prayerAt != null) "Upcoming prayer • ${name.english}" else "${name.english}  ${name.arabic}")
            .setContentText(text)
            .setSubText(zone.id)
            .setWhen(atMillis)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .apply { if (prayerAt != null) setTimeoutAfter((prayerAt - System.currentTimeMillis()).coerceAtLeast(1L)) }
            .setAutoCancel(true)
            .setContentIntent(open)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_BASE + name.ordinal, n)
    }

    private companion object {
        const val STALE_MS = 30 * 60 * 1000L
        const val NOTIFICATION_BASE = 7100
    }
}
