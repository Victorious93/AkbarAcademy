package com.victorious.akbaracademy.location

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class UsZipIndexTest {
    private val index = File("src/main/assets", UsZipIndex.ASSET).inputStream().use(UsZipIndex::load)

    @Test fun preservesLeadingZeroAndReturnsCanonicalCoordinates() {
        val place = requireNotNull(index.find("02108"))
        assertEquals("02108", place.zip)
        assertEquals(42.355097, place.latitude, 0.000001)
        assertEquals(-71.065737, place.longitude, 0.000001)
    }

    @Test fun coversNonContiguousAreasAndRejectsInvalidOrMissingCodes() {
        listOf("00601", "99501", "96813", "90210").forEach { assertNotNull(index.find(it)) }
        listOf("00000", "2108", "02108-1234", "０2108", " 02108").forEach { assertNull(index.find(it)) }
    }
}
