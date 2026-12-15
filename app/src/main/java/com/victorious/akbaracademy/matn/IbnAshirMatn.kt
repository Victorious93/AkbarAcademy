package com.victorious.akbaracademy.matn

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Ibn Ashir (al-Murshid al-Mu'in): empty framework for the purification and prayer chapters.
 *
 * The bundled file app/src/main/assets/matn/ibn_ashir.json is empty on purpose. No matn text is
 * bundled until a source is cleared for reuse. The app never writes or fills in matn text itself.
 *
 * Decision (Dec 14, 2026): Arabic matn only, plus a vocabulary-only word list. No English
 * summaries or explanations are written by the app or by AI. Every explanation slot waits
 * for a qualified Maliki teacher.
 */

/** Fixed texts shown on the Ibn Ashir screens. */
object IbnAshirText {
    const val TITLE = "Ibn Ashir: purification and prayer"
    const val PENDING_TEXT = "Arabic text pending a cleared source"
    const val AWAITING_EXPLANATION = "awaiting teacher's explanation"
    const val VOCAB_STATUS = "draft, teacher review pending"
    const val VOCAB_EMPTY = "No vocabulary entries yet."
    const val VOCAB_NOTE = "Word list only: each entry is an Arabic word, its transliteration and a plain English meaning of that word. No rulings."
}

/** Where the matn text came from. Filled in only when a cleared source is added. */
@Serializable
data class MatnSource(
    val name: String,
    val edition: String,
    val license: String,
    val url: String? = null,
)

/** One verse (bayt) of the matn. [explanation] must stay empty until a teacher writes it. */
@Serializable
data class MatnVerse(
    val number: Int,
    val arabic: String,
    val explanation: String? = null,
)

/** A section inside a chapter, holding verses. [explanation] must stay empty until a teacher writes it. */
@Serializable
data class MatnSection(
    val id: String,
    val title: String,
    val verses: List<MatnVerse> = emptyList(),
    val explanation: String? = null,
)

@Serializable
data class MatnChapter(
    val id: String,
    val title: String,
    val sections: List<MatnSection> = emptyList(),
    val verses: List<MatnVerse> = emptyList(),
)

/** One vocabulary entry: Arabic word, transliteration, plain English gloss of the word only. */
@Serializable
data class VocabEntry(
    val arabic: String,
    val transliteration: String,
    val gloss: String,
    val chapterId: String? = null,
)

@Serializable
data class IbnAshirFile(
    val work: String = "Ibn Ashir (al-Murshid al-Mu'in)",
    val source: MatnSource? = null,
    val chapters: List<MatnChapter> = emptyList(),
    val vocabulary: List<VocabEntry> = emptyList(),
)

/** What the screens show. */
data class IbnAshirContent(
    val work: String,
    val source: MatnSource?,
    val chapters: List<MatnChapter>,
    val vocabulary: List<VocabEntry>,
) {
    /** True while no matn text is bundled. The screens then show [IbnAshirText.PENDING_TEXT]. */
    val isEmpty: Boolean get() = chapters.all { c -> c.verses.isEmpty() && c.sections.all { it.verses.isEmpty() } }

    /** The English explanation shown for any verse or section. Always the same fixed text. */
    fun explanationFor(verse: MatnVerse): String = IbnAshirText.AWAITING_EXPLANATION

    fun explanationFor(section: MatnSection): String = IbnAshirText.AWAITING_EXPLANATION

    /** Every stored explanation value in the file, for checks. */
    fun storedExplanations(): List<String?> =
        chapters.flatMap { c ->
            c.verses.map { it.explanation } + c.sections.flatMap { s -> listOf(s.explanation) + s.verses.map { it.explanation } }
        }
}

object IbnAshirAssets {
    const val DIR = "matn"
    const val FILE = "ibn_ashir.json"

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Reads the matn file. A missing, blank or empty file gives empty content instead of an error.
     * A file that is not valid JSON throws, so a broken file is not hidden.
     */
    fun parse(text: String?): IbnAshirContent {
        val body = text?.removePrefix("\uFEFF")?.trim().orEmpty()
        val file = if (body.isEmpty()) IbnAshirFile() else json.decodeFromString(IbnAshirFile.serializer(), body)
        return IbnAshirContent(file.work, file.source, file.chapters, file.vocabulary)
    }

    suspend fun load(context: Context): IbnAshirContent = withContext(Dispatchers.IO) {
        val text = try {
            context.assets.open("$DIR/$FILE").use { it.readBytes().toString(Charsets.UTF_8) }
        } catch (e: java.io.FileNotFoundException) {
            null
        }
        parse(text)
    }
}
