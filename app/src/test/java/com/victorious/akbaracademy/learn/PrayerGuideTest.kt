package com.victorious.akbaracademy.learn

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerGuideTest {
    private val guide = PrayerGuideAssets.parse(File("src/main/assets/" + PrayerGuideAssets.PATH).readText())

    @Test fun allFivePrayersHaveSeparateModules() {
        assertTrue(guide.modules.map { it.id }.containsAll(listOf("fajr", "dhuhr", "asr", "maghrib", "isha")))
    }

    @Test fun bundledOutlineCannotDisplayUnreviewedInstructions() {
        assertTrue(guide.lessons.isEmpty())
        guide.modules.forEach { m ->
            m.topics.forEach { assertNull(guide.lesson(m.id, it)) }
        }
    }

    @Test fun incompleteReviewCannotDisplayLesson() {
        val draft = PrayerGuideLesson("fajr", "opening", "draft", citation = "source",
            reuseClearance = "", author = "author", reviewer = "", reviewedOn = "")
        assertFalse(draft.isComplete)
        assertNull(guide.copy(lessons = listOf(draft)).lesson("fajr", "opening"))
    }

    @Test fun sourceReferencesResolve() {
        assertEquals(3, guide.sources.size)
        guide.topics.forEach { topic ->
            assertTrue(topic.referenceIds.all { id -> guide.sources.any { it.id == id } })
        }
    }
}
