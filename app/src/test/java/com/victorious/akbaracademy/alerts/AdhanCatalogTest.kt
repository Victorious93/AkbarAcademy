package com.victorious.akbaracademy.alerts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdhanCatalogTest {
    private val rows = (1..5).map { n ->
        val kind = if (n == 5) "FAJR" else "STANDARD"
        "track$n\tVoice $n\tFixture $n\tCC0-1.0\t${n.toString().padStart(64, '0')}\t$kind"
    }

    @Test fun rejectsASetWithNoMatchingRecordingForPartOfTheDay() {
        assertTrue(AdhanCatalog.parse(rows.map { it.replace("FAJR", "STANDARD") }).isEmpty())
        assertTrue(AdhanCatalog.parse(rows.map { it.replace("STANDARD", "FAJR") }).isEmpty())
    }

    @Test fun acceptsFiveDifferentReviewedIdsAndChecksums() {
        assertEquals("adhan/track1.ogg", AdhanCatalog.parse(rows).first().assetPath)
    }

    @Test fun rejectsMissingDuplicateTraversalAndUnknownLicense() {
        assertTrue(AdhanCatalog.parse(rows.dropLast(1)).isEmpty())
        assertTrue(AdhanCatalog.parse(rows.dropLast(1) + rows[0]).isEmpty())
        assertTrue(AdhanCatalog.parse(rows.map { it.replace("track1", "../file") }).isEmpty())
        assertTrue(AdhanCatalog.parse(rows.map { it.replace("CC0-1.0", "unknown") }).isEmpty())
        assertTrue(AdhanCatalog.parse(rows.map { it.replace("STANDARD", "UNREVIEWED") }).isEmpty())
        assertTrue(AdhanCatalog.parse(rows.mapIndexed { i, row ->
            if (i == 4) rows[0].replace("track1", "track5").replace("Voice 1", "Voice 5") else row
        }).isEmpty())
    }

    @Test fun verifiesExactBytesAndRejectsDifferentAudio() {
        val track = AdhanCatalog.parse(rows).first().copy(
            sha256 = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
        )
        assertTrue(track.matches("abc".byteInputStream()))
        assertFalse(track.matches("abd".byteInputStream()))
    }
}
