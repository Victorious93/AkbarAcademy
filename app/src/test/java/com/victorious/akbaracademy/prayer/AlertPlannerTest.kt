package com.victorious.akbaracademy.prayer

import com.batoulapps.adhan2.CalculationMethod
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertPlannerTest {
    private val lat = 24.4672
    private val lon = 39.6111
    private val zone = ZoneId.of("Asia/Riyadh")
    private val date = LocalDate.of(2026, 12, 14)

    private fun next(after: ZonedDateTime, enabled: Set<TimeName> = AlertPlanner.defaultEnabled) =
        AlertPlanner.next(lat, lon, CalculationMethod.MUSLIM_WORLD_LEAGUE, AsrSchool.MALIKI, zone, enabled, after)

    private val day = PrayerCalculator.compute(lat, lon, date, zone)

    @Test
    fun defaultsAreFivePrayersOnSunriseOff() {
        assertEquals(setOf(TimeName.FAJR, TimeName.DHUHR, TimeName.ASR, TimeName.MAGHRIB, TimeName.ISHA), AlertPlanner.defaultEnabled)
        assertTrue(TimeName.SUNRISE !in AlertPlanner.defaultEnabled)
    }

    @Test
    fun nextIsTheFollowingPrayerAndSkipsSunriseByDefault() {
        val n = next(day.of(TimeName.FAJR).plusMinutes(1))
        assertEquals(TimeName.DHUHR, n?.first)
        assertEquals(day.of(TimeName.DHUHR).toInstant(), n?.second?.toInstant())
    }

    @Test
    fun sunriseIsUsedWhenTurnedOn() {
        val n = next(day.of(TimeName.FAJR).plusMinutes(1), AlertPlanner.defaultEnabled + TimeName.SUNRISE)
        assertEquals(TimeName.SUNRISE, n?.first)
    }

    @Test
    fun afterIshaTheNextDayFajrIsScheduled() {
        val after = day.of(TimeName.ISHA).plusMinutes(1)
        val n = next(after)
        assertEquals(TimeName.FAJR, n?.first)
        assertEquals(date.plusDays(1), n?.second?.toLocalDate())
        assertTrue(n!!.second.isAfter(after))
    }

    @Test
    fun exactlyAtAPrayerTimeMovesToTheNextOne() {
        val n = next(day.of(TimeName.DHUHR))
        assertEquals(TimeName.ASR, n?.first)
    }

    @Test
    fun disabledTimesAreSkipped() {
        val only = setOf(TimeName.MAGHRIB)
        assertEquals(TimeName.MAGHRIB, next(day.of(TimeName.FAJR), only)?.first)
        val afterMaghrib = next(day.of(TimeName.MAGHRIB).plusMinutes(1), only)
        assertEquals(TimeName.MAGHRIB, afterMaghrib?.first)
        assertEquals(date.plusDays(1), afterMaghrib?.second?.toLocalDate())
    }

    @Test
    fun nothingEnabledMeansNoAlert() {
        assertNull(next(day.of(TimeName.FAJR), emptySet()))
    }

    @Test
    fun resultIsTheSameInstantNoMatterWhichZoneTheCallerUses() {
        val after = day.of(TimeName.FAJR).plusMinutes(1)
        val a = next(after)
        val b = next(after.withZoneSameInstant(ZoneId.of("America/New_York")))
        assertNotNull(a)
        assertEquals(a?.second?.toInstant(), b?.second?.toInstant())
    }

    @Test
    fun zoneChangesTheWallClockShown() {
        val ny = ZoneId.of("America/New_York")
        val riyadhFajr = PrayerCalculator.compute(lat, lon, date, zone).of(TimeName.FAJR)
        val nyFajr = PrayerCalculator.compute(lat, lon, date, ny).of(TimeName.FAJR)
        assertTrue(riyadhFajr.toLocalTime() != nyFajr.toLocalTime())
    }

    private fun early(after: ZonedDateTime, minutes: Int, enabled: Set<TimeName> = AlertPlanner.defaultEnabled) =
        AlertPlanner.advance(lat, lon, CalculationMethod.MUSLIM_WORLD_LEAGUE, AsrSchool.MALIKI, zone, enabled, after, minutes)

    @Test fun advanceIsOptionalAndNeverTargetsSunrise() {
        val after = day.of(TimeName.FAJR)
        for (minutes in listOf(0, -1, 7, 60)) assertNull(early(after, minutes))
        assertNull(early(after, 10, setOf(TimeName.SUNRISE)))
        assertNull(early(after, 10, emptySet()))
    }

    @Test fun advanceKeepsTheOriginalPrayerAlert() {
        val dhuhr = day.of(TimeName.DHUHR)
        for (minutes in listOf(5, 10, 15, 30)) {
            val due = dhuhr.minusMinutes(minutes.toLong())
            assertEquals(due, early(due.minusSeconds(1), minutes)?.second)
            assertEquals(TimeName.ASR, early(due, minutes)?.first)
            assertEquals(dhuhr, next(due)?.second)
        }
    }

    @Test fun advanceRollsOverToTomorrow() {
        val after = day.of(TimeName.ISHA).withZoneSameInstant(ZoneId.of("America/New_York"))
        assertEquals(next(after)?.second?.minusMinutes(15), early(after, 15)?.second)
    }
}
