package com.victorious.akbaracademy.learn

import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test

/** Checks the Medina guide and the sadl evidence page in assets/medina. */
class MedinaContentTest {
    companion object {
        private const val DIR = "src/main/assets/medina"
        private fun read(name: String) = File("$DIR/$name").readText(Charsets.UTF_8)

        /** SHA-256 of every bundled source text. Any change to a text must fail here. */
        val PINNED = mapOf(
            "layth_reply_to_malik.txt" to "ba600b46a9db3f10048acdead2de9b23a5be45abb5a3b3bc8383feb9fe2308e5",
            "bukhari_794_abu_humayd.txt" to "725b4067c485ca7e3358d9e08151989dcfdc8a04aa828385a09592404173efca",
            "bukhari_724_man_who_prayed_badly.txt" to "fab138051b4bf97dff3a1bf39458123a5c65fd5c80ac658886563b9f6c3acd20",
        )

        fun sha256(f: File): String =
            MessageDigest.getInstance("SHA-256").digest(f.readBytes()).joinToString("") { "%02x".format(it) }

        lateinit var m: MedinaContent

        @BeforeClass
        @JvmStatic
        fun load() {
            m = MedinaAssets.parse(read(MedinaAssets.GUIDE), read(MedinaAssets.SADL), read(MedinaAssets.SOURCES)) {
                read("${MedinaAssets.TEXT_DIR}/$it")
            }
        }
    }

    @Test
    fun bundledSourceTextsMatchTheirPinnedHashes() {
        val onDisk = File("$DIR/${MedinaAssets.TEXT_DIR}").listFiles()!!.filter { it.isFile }.map { it.name }.toSet()
        assertEquals("every bundled text must be pinned, and nothing extra", PINNED.keys, onDisk)
        PINNED.forEach { (name, hash) -> assertEquals(name, hash, sha256(File("$DIR/${MedinaAssets.TEXT_DIR}/$name"))) }
    }

    @Test
    fun everyIncludedItemPointsAtAPinnedFile() {
        val files = m.sources.values.filter { !it.isPending }.map { it.file }
        assertEquals(PINNED.keys, files.toSet())
    }

    @Test
    fun everyPageCarriesTheDraftLabel() {
        assertEquals("Draft, teacher review pending, not a ruling", MedinaText.LABEL)
        assertEquals(MedinaText.LABEL, m.guide.label)
        assertEquals(MedinaText.LABEL, m.sadl.label)
        assertTrue(m.guide.pages.isNotEmpty())
        m.guide.pages.forEach { assertEquals(it.id, MedinaText.LABEL, it.label) }
    }

    @Test
    fun everyEvidenceItemHasAFullCitationOrIsAPendingSlot() {
        m.sources.values.forEach { s ->
            when (s.status) {
                MedinaText.STATUS_INCLUDED -> {
                    val c = assertNotNull(s.id, s.citation).let { s.citation!! }
                    listOf(c.work, c.author, c.location, c.number, c.edition, c.url, c.revisionUrl, c.license)
                        .forEach { assertTrue("${s.id}: blank citation field", it.isNotBlank()) }
                    assertTrue(s.id, c.revisionUrl.startsWith("https://ar.wikisource.org/w/index.php?oldid="))
                    assertNull("${s.id}: included items have no pending reason", s.pendingReason)
                    assertFalse(m.texts[s.id].isNullOrBlank())
                    assertEquals("Source text, word for word", s.slotLabel)
                }
                MedinaText.STATUS_PENDING -> {
                    assertNull("${s.id}: a pending slot must not carry text", s.file)
                    assertNull(s.id, s.citation)
                    assertFalse(s.id, s.pendingReason.isNullOrBlank())
                    assertNull(s.id, m.texts[s.id])
                    assertEquals(MedinaText.SOURCE_PENDING, s.slotLabel)
                }
                else -> throw AssertionError("${s.id}: unknown status ${s.status}")
            }
        }
    }

    @Test
    fun sadlPageListsItsEvidenceAndTheOtherViewLine() {
        assertEquals(5, m.sadl.evidenceIds.size)
        m.sadl.evidenceIds.forEach { assertTrue(it, it in m.sources) }
        assertEquals(
            "The Hanafi, Shafi'i and Hanbali schools hold qabd, and another narration within the Maliki school also holds qabd.",
            m.sadl.otherViews,
        )
    }

    @Test
    fun guideSourceLinksExistAndPendingSlotsAreShown() {
        m.guide.pages.flatMap { it.sourceIds }.forEach { assertTrue(it, it in m.sources) }
        assertTrue(m.sources.values.any { it.isPending })
        assertEquals(MedinaText.SOURCE_PENDING, m.source("malik_letter").slotLabel)
    }

    @Test
    fun sourceTextsAreArabicWithNoWikiMarkupLeft() {
        m.texts.forEach { (id, t) ->
            assertFalse(id, t.contains("{{") || t.contains("[[") || t.contains("'''"))
            val arabic = t.count { it in '\u0600'..'\u06FF' }
            assertTrue(id, arabic > t.length / 2)
        }
    }

    @Test
    fun noEnglishTranslationIsBundledUntilCleared() {
        m.sources.values.filter { !it.isPending }.forEach {
            assertTrue(it.id, it.translation!!.startsWith("English translation pending"))
        }
    }

    @Test
    fun sadlStudyDistinguishesEvidenceFromItsInterpretation() {
        val study = m.sadl.intro.joinToString(" ")
        assertTrue("Include the Maliki juristic source", study.contains("al-Mudawwana"))
        assertTrue("Include explicit evidence for qabd", study.contains("al-Bukhari 740"))
        assertTrue("Do not treat silence as an instruction", study.contains("does not explicitly prescribe sadl"))
    }

    @Test
    fun amalStudyShowsItsLimitsAndPrimaryCounterpoint() {
        val page = m.guide.pages.single { it.id == "hadith" }
        val study = page.paragraphs.joinToString(" ")
        assertTrue(study.contains("transmitted practice"))
        assertTrue(study.contains("reasoned practice"))
        assertTrue(study.contains("not a blanket rule"))
        assertTrue("Attach al-Layth's reply to the discussion itself", "layth_reply" in page.sourceIds)
        assertFalse(m.source("layth_reply").isPending)
    }

    @Test
    fun furtherReadingIsNotQuoted() {
        assertTrue(m.guide.furtherReadingNote.contains("Nothing from these books is quoted"))
        val authors = m.guide.furtherReading.map { it.author }
        assertTrue(authors.any { it.contains("Dutton") })
        assertTrue(authors.any { it.contains("Abd-Allah") })
    }
}
