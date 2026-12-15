package com.victorious.akbaracademy.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.batoulapps.adhan2.CalculationMethod
import com.victorious.akbaracademy.prayer.AsrSchool
import com.victorious.akbaracademy.prayer.PrayerCalculator
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "akbar_settings")

enum class LocationSource { DEVICE, MANUAL }

data class AppSettings(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationSource: LocationSource? = null,
    val method: CalculationMethod = PrayerCalculator.defaultMethod,
    val school: AsrSchool = PrayerCalculator.defaultSchool,
    val hijriOffset: Int = 0,
) {
    val hasLocation: Boolean get() = latitude != null && longitude != null
}

/** Everything is stored on the phone only (DataStore). Nothing is sent anywhere. */
class SettingsRepository(private val context: Context) {
    private object Keys {
        val LAT = doublePreferencesKey("latitude")
        val LON = doublePreferencesKey("longitude")
        val SOURCE = stringPreferencesKey("location_source")
        val METHOD = stringPreferencesKey("calc_method")
        val SCHOOL = stringPreferencesKey("asr_school")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
    }

    val settings: Flow<AppSettings> = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { p ->
            AppSettings(
                latitude = p[Keys.LAT],
                longitude = p[Keys.LON],
                locationSource = p[Keys.SOURCE]?.let { s -> LocationSource.entries.firstOrNull { it.name == s } },
                method = p[Keys.METHOD]?.let { s -> CalculationMethod.entries.firstOrNull { it.name == s } }
                    ?: PrayerCalculator.defaultMethod,
                school = p[Keys.SCHOOL]?.let { s -> AsrSchool.entries.firstOrNull { it.name == s } }
                    ?: PrayerCalculator.defaultSchool,
                hijriOffset = p[Keys.HIJRI_OFFSET] ?: 0,
            )
        }

    suspend fun setLocation(latitude: Double, longitude: Double, source: LocationSource) {
        context.dataStore.edit {
            it[Keys.LAT] = latitude
            it[Keys.LON] = longitude
            it[Keys.SOURCE] = source.name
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
}
