package com.victorious.akbaracademy.alerts

import com.victorious.akbaracademy.prayer.TimeName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdhanRoutingTest {
    private val standard = AdhanTrack("standard", "Fixture", "Fixture", "CC0-1.0", "0".repeat(64), AdhanKind.STANDARD)
    private val fajr = standard.copy(id = "fajr", kind = AdhanKind.FAJR)

    private fun route(
        prayer: TimeName = TimeName.DHUHR,
        selection: String? = AdhanSelection.bind(TimeName.DHUHR, standard),
        advance: Int = 0,
        enabled: Boolean = true,
        allowed: Boolean = true,
    ) = AdhanRouting.trackFor(
        prayer, advance, if (enabled) setOf(prayer) else emptySet(), allowed,
        if (selection == null) emptyMap() else mapOf(prayer to selection), listOf(standard, fajr),
    )

    @Test fun routesOnlyMatchingExplicitAssignments() {
        assertEquals(standard, route())
        assertEquals(fajr, route(TimeName.FAJR, AdhanSelection.bind(TimeName.FAJR, fajr)))
        assertNull(route(TimeName.FAJR))
        assertNull(route(selection = AdhanSelection.bind(TimeName.FAJR, fajr)))
        assertNull(route(selection = "missing"))
        assertNull(route(selection = null))
    }

    @Test fun neverRoutesUnwantedFullAdhan() {
        assertNull(route(prayer = TimeName.SUNRISE))
        assertNull(route(advance = 10))
        assertNull(route(enabled = false))
        assertNull(route(allowed = false))
    }
}
