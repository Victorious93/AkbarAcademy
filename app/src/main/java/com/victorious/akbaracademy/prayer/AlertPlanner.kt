package com.victorious.akbaracademy.prayer

import com.batoulapps.adhan2.CalculationMethod
import java.time.ZoneId
import java.time.ZonedDateTime

/** Works out which alert comes next. Pure logic, so it can be unit tested without a phone. */
object AlertPlanner {
    /** All five prayers on, sunrise off, as the plan says. */
    val defaultEnabled: Set<TimeName> = setOf(TimeName.FAJR, TimeName.DHUHR, TimeName.ASR, TimeName.MAGHRIB, TimeName.ISHA)

    /**
     * The first enabled time strictly after [after]. Looks from yesterday to two days ahead,
     * so the next day is always found even late at night. Returns null if nothing is enabled.
     */
    fun next(
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        school: AsrSchool,
        zone: ZoneId,
        enabled: Set<TimeName>,
        after: ZonedDateTime,
    ): Pair<TimeName, ZonedDateTime>? {
        if (enabled.isEmpty()) return null
        val start = after.withZoneSameInstant(zone).toLocalDate()
        return (-1L..2L)
            .flatMap { PrayerCalculator.compute(latitude, longitude, start.plusDays(it), zone, method, school).times }
            .filter { it.first in enabled && it.second.isAfter(after) }
            .minByOrNull { it.second.toInstant() }
    }
}
