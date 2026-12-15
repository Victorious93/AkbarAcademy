package com.victorious.akbaracademy.hijri

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class HijriCalendarTest {
    @Test
    fun firstOfRamadan1445() {
        // Umm al-Qura: 1 Ramadan 1445 = 11 March 2024.
        val h = HijriCalendar.from(LocalDate.of(2024, 3, 11))
        assertEquals(HijriCalendar.Hijri(1, 9, 1445), h)
        assertEquals("1 Ramadan 1445 AH", h.english)
    }

    @Test
    fun offsetShiftsAndIsClamped() {
        val base = LocalDate.of(2024, 3, 11)
        assertEquals(2, HijriCalendar.from(base, 1).day)
        assertEquals(HijriCalendar.from(base, 2), HijriCalendar.from(base, 9))
    }
}
