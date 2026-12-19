package com.victorious.akbaracademy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.victorious.akbaracademy.data.AppSettings
import com.victorious.akbaracademy.learn.MedinaContent
import com.victorious.akbaracademy.quran.QuranBook
import com.victorious.akbaracademy.hijri.HijriCalendar
import com.victorious.akbaracademy.prayer.PrayerCalculator
import com.victorious.akbaracademy.prayer.TimeName
import com.victorious.akbaracademy.prayer.displayName
import com.victorious.akbaracademy.ui.theme.Cyan
import com.victorious.akbaracademy.ui.theme.NeonGreen
import com.victorious.akbaracademy.ui.theme.TextBright
import com.victorious.akbaracademy.ui.theme.Muted
import com.victorious.akbaracademy.ui.theme.Night
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.coroutines.delay

private val timeFormat: DateTimeFormatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
private val dateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault())

@Composable
fun HomeScreen(settings: AppSettings, onSetLocation: () -> Unit, book: QuranBook? = null, medina: MedinaContent? = null) {
    val zone = settings.zone
    var now by remember(zone) { mutableStateOf(ZonedDateTime.now(zone)) }
    LaunchedEffect(zone) {
        while (true) {
            delay(30_000)
            now = ZonedDateTime.now(zone)
        }
    }
    val today = now.toLocalDate()
    val hijri = remember(today, settings.hijriOffset) { HijriCalendar.from(today, settings.hijriOffset) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column {
            Text("Akbar Academy", color = NeonGreen, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("School of Madinah · Maliki", color = Muted, style = MaterialTheme.typography.bodyMedium)
        }

        NightCard {
            Text(today.format(dateFormat), color = TextBright, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(hijri.arabic, color = Cyan, style = MaterialTheme.typography.titleLarge)
            Text(hijri.english, color = Cyan, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                "Calculated Hijri date (Umm al-Qura tables). It may differ by a day from local moon sighting. " +
                    "You can adjust it in Settings.",
                color = Muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        val lat = settings.latitude
        val lon = settings.longitude
        if (lat == null || lon == null) {
            NightCard {
                SectionTitle("Prayer times")
                Text("Set your location to see today's prayer times.", color = TextBright)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onSetLocation,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Night),
                ) { Text("Set location") }
            }
        } else {
            val day = remember(lat, lon, today, zone, settings.method, settings.school) {
                PrayerCalculator.compute(lat, lon, today, zone, settings.method, settings.school)
            }
            val next = day.nextPrayerAfter(now)
            val tomorrowFajr = if (next == null) {
                remember(lat, lon, today, zone, settings.method, settings.school) {
                    PrayerCalculator.compute(lat, lon, today.plusDays(1), zone, settings.method, settings.school)
                        .of(TimeName.FAJR)
                }
            } else null

            NightCard {
                SectionTitle("Prayer times today")
                day.times.forEach { (name, time) ->
                    val isNext = next?.first == name
                    PrayerRow(name, time.format(timeFormat), isNext)
                }
                Spacer(Modifier.height(10.dp))
                val nextText = when {
                    next != null -> "Next: ${next.first.english} at ${next.second.format(timeFormat)}"
                    tomorrowFajr != null -> "Next: Fajr tomorrow at ${tomorrowFajr.format(timeFormat)}"
                    else -> ""
                }
                Text(nextText, color = Cyan, style = MaterialTheme.typography.bodyLarge)
            }

        }

        DailyKnowledgeCard(today, book, medina)

        if (lat != null && lon != null) {
            NightCard {
                SectionTitle("How these are calculated")
                Text("Method: ${settings.method.displayName()}", color = TextBright, style = MaterialTheme.typography.bodyMedium)
                Text("Asr: ${settings.school.label}", color = TextBright, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Location: %.4f, %.4f".format(Locale.US, lat, lon),
                    color = Muted,
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    "Time zone: ${zone.id}. Change method, location or time zone in Settings.",
                    color = Muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        NightCard {
            SectionTitle("Adhan alerts")
            val on = settings.alertsEnabled.sortedBy { it.ordinal }
            Text(
                if (on.isEmpty()) "All alerts are off." else "On for: " + on.joinToString(", ") { it.english },
                color = TextBright,
            )
            Text("Change this in Settings.", color = Muted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun PrayerRow(name: TimeName, time: String, isNext: Boolean) {
    val bg = if (isNext) Cyan.copy(alpha = 0.18f) else Color.Transparent
    val nameColor = when {
        isNext -> Cyan
        name.isPrayer -> TextBright
        else -> Muted
    }
    Row(
        Modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(name.english, color = nameColor, style = MaterialTheme.typography.titleMedium)
            if (!name.isPrayer) {
                Text("Not a prayer time", color = Muted, style = MaterialTheme.typography.labelSmall)
            }
        }
        Text(name.arabic, color = NeonGreen, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(end = 16.dp))
        Text(time, color = if (isNext) Cyan else TextBright, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}
