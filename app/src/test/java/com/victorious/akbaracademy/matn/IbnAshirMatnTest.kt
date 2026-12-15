package com.victorious.akbaracademy.matn

import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks the empty Ibn Ashir framework. Tests run from the app folder, so assets are read straight from src. */
class IbnAshirMatnTest {
    private val asset = File("src/main/assets/matn/ibn_ashir.json")
    private fun bundled() = IbnAshirAssets.parse(asset.readText(Charsets.UTF_8))

    // A tiny sample used only to test the reader. It is not matn text and is not bundled.
    private val sample = """
        {"chapters":[{"id":"c1","title":"Chapter one","verses":[{"number":1,"arabic":"x"}],
          "sections":[{"id":"s1","title":"Section one","verses":[{"number":2,"arabic":"y","explanation":"filled by mistake"}]}]}]}
    """.trimIndent()

    @Test
    fun placeholderTextsAreExact() {
        assertEquals("Arabic text pending a cleared source", IbnAshirText.PENDING_TEXT)
        assertEquals("awaiting teacher's explanation", IbnAshirText.AWAITING_EXPLANATION)
        assertEquals("draft, teacher review pending", IbnAshirText.VOCAB_STATUS)
    }

    @Test
    fun bundledMatnAssetExistsAndIsEmpty() {
        assertTrue("matn asset is missing", asset.isFile)
        val c = bundled()
        assertTrue(c.chapters.isEmpty())
        assertTrue(c.isEmpty)
        assertNull(c.source)
    }

    @Test
    fun bundledMatnAssetHasNoArabicText() {
        val raw = asset.readText(Charsets.UTF_8)
        assertFalse("no Arabic letters should be bundled yet", raw.any { it in '\u0600'..'\u06FF' })
    }

    @Test
    fun everyExplanationSlotInTheBundledFileIsEmpty() {
        bundled().storedExplanations().forEach { assertTrue(it.isNullOrBlank()) }
        // Also check the raw JSON, in case a field is added that the model does not read.
        val root = Json.parseToJsonElement(asset.readText(Charsets.UTF_8)).jsonObject
        fun walk(e: JsonElement) {
            when (e) {
                is JsonObject -> e.forEach { (k, v) ->
                    if (k == "explanation") assertTrue("explanation slot must be empty", v.toString() == "null" || v.toString() == "\"\"")
                    walk(v)
                }
                is JsonArray -> e.forEach { walk(it) }
                else -> {}
            }
        }
        walk(root)
        assertTrue(root["chapters"]!!.jsonArray.isEmpty())
    }

    @Test
    fun vocabularyListIsEmptyAndMarkedDraft() {
        assertTrue(bundled().vocabulary.isEmpty())
        assertEquals("draft, teacher review pending", IbnAshirText.VOCAB_STATUS)
    }

    @Test
    fun emptyOrMissingMatnAssetGivesEmptyContent() {
        listOf(null, "", "   \n", "\uFEFF", "{}").forEach { text ->
            val c = IbnAshirAssets.parse(text)
            assertTrue("text=<$text>", c.isEmpty)
            assertTrue(c.chapters.isEmpty())
            assertTrue(c.vocabulary.isEmpty())
        }
        val emptyChapters = IbnAshirAssets.parse("""{"chapters":[{"id":"p","title":"Purification","sections":[],"verses":[]}]}""")
        assertTrue(emptyChapters.isEmpty)
        assertEquals(1, emptyChapters.chapters.size)
    }

    @Test
    fun readerLoadsChaptersSectionsAndVerses() {
        val c = IbnAshirAssets.parse(sample)
        assertFalse(c.isEmpty)
        assertEquals(1, c.chapters.size)
        assertEquals(1, c.chapters[0].verses.size)
        assertEquals(1, c.chapters[0].sections[0].verses.size)
    }

    @Test
    fun explanationShownIsAlwaysAwaitingTeacherEvenIfTheFileHasText() {
        val c = IbnAshirAssets.parse(sample)
        val verse = c.chapters[0].verses[0]
        val section = c.chapters[0].sections[0]
        assertEquals("awaiting teacher's explanation", c.explanationFor(verse))
        assertEquals("awaiting teacher's explanation", c.explanationFor(section))
        assertEquals("awaiting teacher's explanation", c.explanationFor(section.verses[0]))
        // The stored value is kept only so a review can spot text that should not be there.
        assertTrue(c.storedExplanations().any { it == "filled by mistake" })
    }

    @Test
    fun brokenJsonIsReported() {
        assertTrue(runCatching { IbnAshirAssets.parse("{not json") }.isFailure)
    }
}
