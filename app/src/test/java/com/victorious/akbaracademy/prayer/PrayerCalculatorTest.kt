package com.victorious.akbaracademy.prayer

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.Madhab
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerCalculatorTest {
    // Madinah, fixed date.
    private val lat = 24.4672
    private val lon = 39.6111
    private val date = LocalDate.of(2026, 12, 14)
    private val zone = ZoneId.of("Asia/Riyadh")

    @Test
    fun mwlDefaultsMatchPlan() {
        val p = PrayerCalculator.parameters(CalculationMethod.MUSLIM_WORLD_LEAGUE, AsrSchool.MALIKI)
        assertEquals(18.0, p.fajrAngle, 0.0001)
        assertEquals(17.0, p.ishaAngle, 0.0001)
        assertEquals(Madhab.SHAFI, p.madhab)
        assertEquals(CalculationMethod.MUSLIM_WORLD_LEAGUE, PrayerCalculator.defaultMethod)
        assertEquals(AsrSchool.MALIKI, PrayerCalculator.defaultSchool)
    }

    @Test
    fun mwlMalikiTimesAreOrderedAndSane() {
        val day = PrayerCalculator.compute(lat, lon, date, zone, CalculationMethod.MUSLIM_WORLD_LEAGUE, AsrSchool.MALIKI)
        val times = day.times.map { it.second }
        assertEquals(6, times.size)
        for (i in 1 until times.size) {
            assertTrue("${day.times[i].first} should be after ${day.times[i - 1].first}", times[i].isAfter(times[i - 1]))
        }
        times.forEach { assertEquals(date, it.toLocalDate()) }
        fun between(t: LocalTime, from: String, to: String) =
            assertTrue("$t not in $from..$to", !t.isBefore(LocalTime.parse(from)) && !t.isAfter(LocalTime.parse(to)))
        between(day.of(TimeName.FAJR).toLocalTime(), "04:45", "06:15")
        between(day.of(TimeName.SUNRISE).toLocalTime(), "06:15", "07:30")
        between(day.of(TimeName.DHUHR).toLocalTime(), "11:45", "12:45")
        between(day.of(TimeName.ASR).toLocalTime(), "14:45", "15:45")
        between(day.of(TimeName.MAGHRIB).toLocalTime(), "17:00", "18:15")
        between(day.of(TimeName.ISHA).toLocalTime(), "18:15", "19:45")
    }

    @Test
    fun hanafiAsrIsLaterThanMalikiAsr() {
        val maliki = PrayerCalculator.compute(lat, lon, date, zone, school = AsrSchool.MALIKI).of(TimeName.ASR)
        val hanafi = PrayerCalculator.compute(lat, lon, date, zone, school = AsrSchool.HANAFI).of(TimeName.ASR)
        assertTrue(hanafi.isAfter(maliki))
    }

    @Test
    fun nextPrayerSkipsSunrise() {
        val day = PrayerCalculator.compute(lat, lon, date, zone)
        val justAfterFajr = day.of(TimeName.FAJR).plusMinutes(1)
        assertEquals(TimeName.DHUHR, day.nextPrayerAfter(justAfterFajr)?.first)
        assertEquals(null, day.nextPrayerAfter(day.of(TimeName.ISHA).plusMinutes(1)))
    }

    @Test
    fun qiblaFromNewYorkIsAbout58Degrees() {
        val q = PrayerCalculator.qibla(40.7128, -74.0059)
        assertEquals(58.48, q, 0.5)
    }
}
