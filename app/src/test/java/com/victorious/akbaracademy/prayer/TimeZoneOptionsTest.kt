package com.victorious.akbaracademy.prayer

import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeZoneOptionsTest {
    @Test
    fun listHasRealZonesAndNoEtcOrSystemV() {
        val all = TimeZoneOptions.all
        assertTrue("Asia/Riyadh" in all)
        assertTrue("America/New_York" in all)
        assertTrue(all.none { it.startsWith("Etc/") || it.startsWith("SystemV/") })
        assertEquals(all.sorted(), all)
    }

    @Test
    fun searchIgnoresCaseAndUnderscores() {
        assertTrue("America/New_York" in TimeZoneOptions.search("new york"))
        assertTrue("Asia/Riyadh" in TimeZoneOptions.search("RIYADH"))
        assertEquals(emptyList<String>(), TimeZoneOptions.search("   "))
        assertEquals(emptyList<String>(), TimeZoneOptions.search("zzzzzz"))
        assertTrue(TimeZoneOptions.search("a", limit = 3).size <= 3)
    }

    @Test
    fun labelShowsOffset() {
        val winter = Instant.parse("2026-12-14T12:00:00Z")
        assertEquals("Asia/Riyadh (UTC+03:00)", TimeZoneOptions.label("Asia/Riyadh", winter))
        assertEquals("America/New York (UTC-05:00)", TimeZoneOptions.label("America/New_York", winter))
        assertEquals("Europe/London (UTC+00:00)", TimeZoneOptions.label("Europe/London", winter))
    }

    @Test
    fun parseHandlesBadInput() {
        assertEquals(ZoneId.of("Asia/Riyadh"), TimeZoneOptions.parse("Asia/Riyadh"))
        assertNull(TimeZoneOptions.parse("Not/AZone"))
        assertNull(TimeZoneOptions.parse(null))
        assertNotNull(TimeZoneOptions.parse("UTC"))
    }
}
