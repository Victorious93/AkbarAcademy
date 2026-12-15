package com.victorious.akbaracademy.prayer

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.CalculationParameters
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.Madhab
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.Qibla
import com.batoulapps.adhan2.data.DateComponents
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** Which shadow length starts Asr. Default is MALIKI (one shadow length), as the project plan decides. */
enum class AsrSchool(val madhab: Madhab, val label: String) {
    MALIKI(Madhab.SHAFI, "Maliki: one shadow length (default)"),
    HANAFI(Madhab.HANAFI, "Hanafi: two shadow lengths"),
}

/** Methods the user can pick. OTHER is left out because it has no angles set. */
val selectableMethods: List<CalculationMethod> =
    CalculationMethod.entries.filter { it != CalculationMethod.OTHER }

fun CalculationMethod.displayName(): String = when (this) {
    CalculationMethod.MUSLIM_WORLD_LEAGUE -> "Muslim World League"
    CalculationMethod.EGYPTIAN -> "Egyptian General Authority"
    CalculationMethod.KARACHI -> "University of Islamic Sciences, Karachi"
    CalculationMethod.UMM_AL_QURA -> "Umm al-Qura, Makkah"
    CalculationMethod.DUBAI -> "Dubai"
    CalculationMethod.MOON_SIGHTING_COMMITTEE -> "Moonsighting Committee"
    CalculationMethod.NORTH_AMERICA -> "ISNA (North America)"
    CalculationMethod.KUWAIT -> "Kuwait"
    CalculationMethod.QATAR -> "Qatar"
    CalculationMethod.SINGAPORE -> "Singapore"
    CalculationMethod.TURKEY -> "Turkey (Diyanet)"
    CalculationMethod.OTHER -> "Custom"
}

/** Short angle summary read from the library itself, so the label always matches the math. */
fun CalculationMethod.angleSummary(): String {
    val p = parameters
    val isha = if (p.ishaInterval > 0) "Isha ${p.ishaInterval} min after Maghrib" else "Isha ${fmt(p.ishaAngle)}°"
    return "Fajr ${fmt(p.fajrAngle)}°, $isha"
}

private fun fmt(d: Double): String = if (d % 1.0 == 0.0) d.toInt().toString() else d.toString()

enum class TimeName(val english: String, val arabic: String, val isPrayer: Boolean) {
    FAJR("Fajr", "الفجر", true),
    SUNRISE("Sunrise", "الشروق", false),
    DHUHR("Dhuhr", "الظهر", true),
    ASR("Asr", "العصر", true),
    MAGHRIB("Maghrib", "المغرب", true),
    ISHA("Isha", "العشاء", true),
}

data class DayTimes(val date: LocalDate, val times: List<Pair<TimeName, ZonedDateTime>>) {
    fun of(name: TimeName): ZonedDateTime = times.first { it.first == name }.second

    /** The next prayer (not sunrise) after [now], or null when Isha has passed. */
    fun nextPrayerAfter(now: ZonedDateTime): Pair<TimeName, ZonedDateTime>? =
        times.firstOrNull { it.first.isPrayer && it.second.isAfter(now) }
}

object PrayerCalculator {
    val defaultMethod: CalculationMethod = CalculationMethod.MUSLIM_WORLD_LEAGUE
    val defaultSchool: AsrSchool = AsrSchool.MALIKI

    fun parameters(method: CalculationMethod, school: AsrSchool): CalculationParameters =
        method.parameters.copy(madhab = school.madhab)

    fun compute(
        latitude: Double,
        longitude: Double,
        date: LocalDate,
        zone: ZoneId,
        method: CalculationMethod = defaultMethod,
        school: AsrSchool = defaultSchool,
    ): DayTimes {
        val coordinates = Coordinates(latitude, longitude)
        val pt = PrayerTimes(
            coordinates,
            DateComponents(date.year, date.monthValue, date.dayOfMonth),
            parameters(method, school),
        )
        fun z(i: kotlin.time.Instant): ZonedDateTime =
            Instant.ofEpochMilli(i.toEpochMilliseconds()).atZone(zone)
        return DayTimes(
            date,
            listOf(
                TimeName.FAJR to z(pt.fajr),
                TimeName.SUNRISE to z(pt.sunrise),
                TimeName.DHUHR to z(pt.dhuhr),
                TimeName.ASR to z(pt.asr),
                TimeName.MAGHRIB to z(pt.maghrib),
                TimeName.ISHA to z(pt.isha),
            ),
        )
    }

    /** Qibla bearing in degrees clockwise from true north. */
    fun qibla(latitude: Double, longitude: Double): Double = Qibla(Coordinates(latitude, longitude)).direction
}
