package com.victorious.akbaracademy.alerts

import com.victorious.akbaracademy.prayer.TimeName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdhanSelectionTest {
    private val standard = AdhanTrack("voice", "Voice", "Fixture", "CC0-1.0", "a".repeat(64), AdhanKind.STANDARD)
    private val fajr = standard.copy(id = "fajr", kind = AdhanKind.FAJR)
    private val prayer = TimeName.DHUHR

    @Test fun restoresExactRecordingAndDoesNotReuseAnIdForChangedBytes() {
        val saved = AdhanSelection.bind(prayer, standard)
        assertEquals(standard, AdhanSelection.find(prayer, saved, listOf(standard)))
        assertNull(AdhanSelection.find(prayer, saved, listOf(standard.copy(sha256 = "b".repeat(64)))))
        assertNull(AdhanSelection.find(prayer, saved, listOf(standard, standard)))
    }

    @Test fun refusesWrongPrayerTypeAndMalformedSettings() {
        assertNull(AdhanSelection.bind(TimeName.SUNRISE, standard))
        assertNull(AdhanSelection.bind(TimeName.FAJR, standard))
        assertNull(AdhanSelection.bind(prayer, fajr))
        assertNull(AdhanSelection.find(prayer, "voice", listOf(standard)))
        assertNull(AdhanSelection.find(prayer, null, listOf(standard)))
        assertNull(AdhanSelection.find(TimeName.FAJR, AdhanSelection.bind(prayer, standard), listOf(standard)))
    }
}
