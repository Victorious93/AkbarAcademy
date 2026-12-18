package com.victorious.akbaracademy.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.batoulapps.adhan2.CalculationMethod
import com.victorious.akbaracademy.alerts.AdhanSelection
import com.victorious.akbaracademy.alerts.AdhanTrack
import com.victorious.akbaracademy.prayer.AsrSchool
import com.victorious.akbaracademy.prayer.AlertPlanner
import com.victorious.akbaracademy.prayer.PrayerCalculator
import com.victorious.akbaracademy.prayer.TimeName
import com.victorious.akbaracademy.prayer.TimeZoneOptions
import java.time.ZoneId
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "akbar_settings")

enum class LocationSource { DEVICE, MANUAL, US_ZIP }

data class AppSettings(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationSource: LocationSource? = null,
    val method: CalculationMethod = PrayerCalculator.defaultMethod,
    val school: AsrSchool = PrayerCalculator.defaultSchool,
    val hijriOffset: Int = 0,
    /** Chosen time zone id, or null to use the phone's own time zone. */
    val timeZoneId: String? = null,
    /** Which times get an alert. Default: five prayers on, sunrise off. */
    val customChannels: Set<TimeName> = emptySet(),
    val advanceMinutes: Int = 0,
    val alertsEnabled: Set<TimeName> = AlertPlanner.defaultEnabled,
    val locationZip: String? = null,
    internal val adhanSelections: Map<TimeName, String> = emptyMap(),
) {
    val hasLocation: Boolean get() = latitude != null && longitude != null

    /** The zone used for dates and times on screen and for alerts. */
    val zone: ZoneId get() = TimeZoneOptions.parse(timeZoneId) ?: ZoneId.systemDefault()
}

/** Everything is stored on the phone only (DataStore). Nothing is sent anywhere. */
class SettingsRepository(private val context: Context) {
    private object Keys {
        val LAT = doublePreferencesKey("latitude")
        val LON = doublePreferencesKey("longitude")
        val SOURCE = stringPreferencesKey("location_source")
        val ZIP = stringPreferencesKey("location_zip")
        val METHOD = stringPreferencesKey("calc_method")
        val SCHOOL = stringPreferencesKey("asr_school")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val TIME_ZONE = stringPreferencesKey("time_zone")
        val CUSTOM = stringSetPreferencesKey("custom_prayer_channels")
        val ADVANCE = intPreferencesKey("advance_minutes")
        val ALERTS = stringSetPreferencesKey("alerts_enabled")
        fun adhan(prayer: TimeName) = stringPreferencesKey("adhan_recording_" + prayer.name)
    }

    val settings: Flow<AppSettings> = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { p ->
            AppSettings(
                locationZip = p[Keys.ZIP]?.takeIf { p[Keys.SOURCE] == LocationSource.US_ZIP.name },
                latitude = p[Keys.LAT],
                longitude = p[Keys.LON],
                locationSource = p[Keys.SOURCE]?.let { s -> LocationSource.entries.firstOrNull { it.name == s } },
                method = p[Keys.METHOD]?.let { s -> CalculationMethod.entries.firstOrNull { it.name == s } }
                    ?: PrayerCalculator.defaultMethod,
                school = p[Keys.SCHOOL]?.let { s -> AsrSchool.entries.firstOrNull { it.name == s } }
                    ?: PrayerCalculator.defaultSchool,
                hijriOffset = p[Keys.HIJRI_OFFSET] ?: 0,
                timeZoneId = p[Keys.TIME_ZONE]?.takeIf { TimeZoneOptions.parse(it) != null },
                customChannels = TimeName.entries.filter { it.name in p[Keys.CUSTOM].orEmpty() }.toSet(),
                adhanSelections = TimeName.entries.filter { it.isPrayer }.mapNotNull { prayer ->
                    p[Keys.adhan(prayer)]?.let { prayer to it }
                }.toMap(),
                advanceMinutes = p[Keys.ADVANCE]?.takeIf { it in AlertPlanner.leads } ?: 0,
                alertsEnabled = p[Keys.ALERTS]
                    ?.mapNotNull { n -> TimeName.entries.firstOrNull { it.name == n } }
                    ?.toSet()
                    ?: AlertPlanner.defaultEnabled,
            )
        }

    suspend fun setLocation(latitude: Double, longitude: Double, source: LocationSource, zip: String? = null) {
        context.dataStore.edit {
            it[Keys.LAT] = latitude
            it[Keys.LON] = longitude
            it[Keys.SOURCE] = source.name
            if (source == LocationSource.US_ZIP && zip != null) it[Keys.ZIP] = zip else it.remove(Keys.ZIP)
        }
    }

    suspend fun setMethod(method: CalculationMethod) {
        context.dataStore.edit { it[Keys.METHOD] = method.name }
    }

    suspend fun setSchool(school: AsrSchool) {
        context.dataStore.edit { it[Keys.SCHOOL] = school.name }
    }

    suspend fun setHijriOffset(offset: Int) {
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = offset }
    }

    /** Pass null to go back to the phone's own time zone. */
    suspend fun setTimeZone(id: String?) {
        context.dataStore.edit { if (id == null) it.remove(Keys.TIME_ZONE) else it[Keys.TIME_ZONE] = id }
    }

    suspend fun setCustomChannel(name: TimeName, enabled: Boolean) {
        context.dataStore.edit {
            val current = it[Keys.CUSTOM].orEmpty()
            it[Keys.CUSTOM] = if (enabled) current + name.name else current - name.name
        }
    }

    internal suspend fun setAdhanSelection(prayer: TimeName, track: AdhanTrack?) {
        if (!prayer.isPrayer) return
        val value = if (track == null) null else AdhanSelection.bind(prayer, track) ?: return
        context.dataStore.edit { preferences ->
            val key = Keys.adhan(prayer)
            if (value == null) preferences.remove(key) else preferences[key] = value
        }
    }

    suspend fun setAdvance(minutes: Int) {
        require(minutes in AlertPlanner.leads)
        context.dataStore.edit { it[Keys.ADVANCE] = minutes }
    }

    suspend fun setAlertEnabled(name: TimeName, enabled: Boolean) {
        context.dataStore.edit {
            val current = it[Keys.ALERTS]
                ?.mapNotNull { n -> TimeName.entries.firstOrNull { e -> e.name == n } }
                ?.toSet()
                ?: AlertPlanner.defaultEnabled
            val updated = if (enabled) current + name else current - name
            it[Keys.ALERTS] = updated.map { n -> n.name }.toSet()
        }
    }
}
