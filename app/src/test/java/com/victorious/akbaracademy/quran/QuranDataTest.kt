package com.victorious.akbaracademy.quran

import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test

/** Checks the bundled Tanzil files. They run from the app module folder, so assets are read straight from src. */
class QuranDataTest {
    companion object {
        private val dir = File("src/main/assets/quran")
        private fun bytes(name: String) = File(dir, name).readBytes()
        private fun text(name: String) = bytes(name).toString(Charsets.UTF_8)
        private fun sha256(b: ByteArray) = MessageDigest.getInstance("SHA-256").digest(b)
            .joinToString("") { "%02x".format(it) }

        lateinit var book: QuranBook

        @BeforeClass
        @JvmStatic
        fun load() {
            book = QuranParser.build(text("quran-uthmani.txt"), text("en.pickthall.txt"), text("quran-data.xml"))
        }
    }

    @Test
    fun has114SurahsAnd6236Ayahs() {
        assertEquals(114, book.surahs.size)
        assertEquals(6236, book.totalAyahs)
        assertEquals(6236, book.surahs.sumOf { it.ayahCount })
    }

    @Test
    fun alFatihaHasSevenAyahsAndIsMeccan() {
        val fatiha = book.surah(1)
        assertEquals(7, fatiha.ayahCount)
        assertEquals(7, book.ayahs(1).size)
        assertEquals("Al-Faatiha", fatiha.transliteratedName)
        assertEquals(RevelationType.MECCAN, fatiha.type)
        assertEquals(286, book.surah(2).ayahCount)
        assertEquals(RevelationType.MEDINAN, book.surah(2).type)
    }

    /** The bundled files must stay exactly as downloaded from Tanzil. If you change them this fails on purpose. */
    @Test
    fun bundledFilesAreUnchangedFromTanzil() {
        assertEquals("6933e133dd56db778c801bf738848454e43648105a151e8d84d86a7cae39ec5f", sha256(bytes("quran-uthmani.txt")))
        assertEquals("4aabbfa9d96796f5a6b0217d2c39dce1a3084f772bf6f2650e37082a774e3cc7", sha256(bytes("en.pickthall.txt")))
        assertEquals("8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a", sha256(bytes("quran-data.xml")))
    }

    @Test
    fun tanzilCopyrightHeaderIsKept() {
        val t = text("quran-uthmani.txt")
        assertTrue(t.contains("Tanzil Quran Text (Uthmani, Version 1.1)"))
        assertTrue(t.contains("License: Creative Commons Attribution 3.0"))
        assertTrue(t.contains("CHANGING IT IS NOT ALLOWED"))
        val notice = QuranParser.notice(t).joinToString("\n")
        assertTrue(notice.contains("Copyright (C) 2007-2026 Tanzil Project"))
    }

    /** Spot check: the text the app shows is byte-for-byte the text on the matching line of the source file. */
    @Test
    fun spotCheckAyahsMatchSourceFileBytes() {
        val raw = bytes("quran-uthmani.txt")
        val lines = String(raw, Charsets.UTF_8).split('\n')
        for ((s, a) in listOf(1 to 2, 2 to 255, 36 to 1, 112 to 1, 114 to 6)) {
            val line = lines.first { it.startsWith("$s|$a|") }
            val expectedBytes = line.substring("$s|$a|".length).toByteArray(Charsets.UTF_8)
            assertArrayEquals("$s:$a", expectedBytes, book.rawArabic(s, a).toByteArray(Charsets.UTF_8))
        }
        // Al-Fatiha 1:2, written out here independently of the file.
        assertEquals(
            "\u0671\u0644\u0652\u062d\u064e\u0645\u0652\u062f\u064f \u0644\u0650\u0644\u0651\u064e\u0647\u0650 " +
                "\u0631\u064e\u0628\u0651\u0650 \u0671\u0644\u0652\u0639\u064e\u0640\u0670\u0644\u064e\u0645\u0650\u064a\u0646\u064e",
            book.rawArabic(1, 2),
        )
    }

    @Test
    fun pickthallSpotCheck() {
        assertEquals("Praise be to Allah, Lord of the Worlds,", book.rawEnglish(1, 2))
        assertEquals("Alif. Lam. Mim.", book.rawEnglish(2, 1))
    }

    @Test
    fun bismillahIsAyahOneOfFatihaAndNotAddedElsewhere() {
        val f1 = book.ayah(1, 1)
        assertNull(f1.bismillah)
        assertEquals(book.bismillah, f1.arabic)
        assertEquals(7, book.ayahs(1).size)
        // At-Tawbah: no Bismillah.
        assertNull(book.ayah(9, 1).bismillah)
        assertFalse(book.surah(9).hasSeparateBismillah)
        assertFalse(book.surah(1).hasSeparateBismillah)
    }

    @Test
    fun bismillahIsSplitOffEverySurahExceptFatihaAndTawba() {
        for (s in 2..114) {
            val a = book.ayah(s, 1)
            val raw = book.rawArabic(s, 1)
            if (s == 9) {
                assertNull(a.bismillah)
                assertEquals(raw, a.arabic)
            } else {
                assertEquals("surah $s", book.bismillah, a.bismillah)
                // Nothing is lost: the original line is the Bismillah prefix, a space, then the ayah text.
                assertTrue("surah $s", raw.endsWith(" " + a.arabic))
                val prefix = raw.removeSuffix(" " + a.arabic)
                if (s == 95 || s == 97) {
                    // Tanzil 1.1 writes an extra shadda on the first word here. We show the normal Bismillah and
                    // leave the file alone.
                    assertEquals(book.bismillah, prefix.replaceFirst("\u0628\u0651", "\u0628"))
                } else {
                    assertEquals("surah $s", book.bismillah, prefix)
                }
            }
        }
        // Every other ayah is shown exactly as in the file.
        assertEquals(book.rawArabic(2, 2), book.ayah(2, 2).arabic)
    }

    @Test
    fun surahMetadataIsComplete() {
        book.surahs.forEach { s ->
            assertTrue(s.arabicName.isNotBlank())
            assertTrue(s.englishName.isNotBlank())
            assertTrue("surah ${s.number} has no place", s.type != null)
        }
        assertEquals(RevelationType.MEDINAN, book.surah(9).type)
        assertEquals("التوبة", book.surah(9).arabicName)
    }
}
