package com.victorious.akbaracademy.learn

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId

class DailyKnowledgeTest {
    @Test fun dateSelectsStableSourcesAndRotatesAcrossMidnight() {
        val day = LocalDate.ofEpochDay(0)
        assertEquals(DailyAyah(2, 153), DailyKnowledge.ayah(day))
        assertEquals(DailyKnowledge.ayah(day), DailyKnowledge.ayah(LocalDate.parse("1970-01-01")))
        assertNotEquals(DailyKnowledge.ayah(day), DailyKnowledge.ayah(day.plusDays(1)))
        assertEquals(DailyKnowledge.ayah(day), DailyKnowledge.ayah(day.plusDays(5)))
        assertEquals("abu_humayd", DailyKnowledge.hadith(day))
        assertEquals("man_who_prayed_badly", DailyKnowledge.hadith(day.plusDays(1)))
        assertEquals("abu_humayd", DailyKnowledge.hadith(day.plusDays(2)))
    }

    @Test fun priorDatesWrapAndSelectionFollowsLocalDate() {
        val instant = Instant.parse("1970-01-01T01:00:00Z")
        val utc = instant.atZone(ZoneId.of("UTC")).toLocalDate()
        val west = instant.atZone(ZoneId.of("America/New_York")).toLocalDate()
        assertEquals(DailyAyah(103, 3), DailyKnowledge.ayah(west))
        assertNotEquals(DailyKnowledge.ayah(utc), DailyKnowledge.ayah(west))
        assertEquals("man_who_prayed_badly", DailyKnowledge.hadith(west))
    }
}
