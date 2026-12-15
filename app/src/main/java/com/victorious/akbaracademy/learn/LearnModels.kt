package com.victorious.akbaracademy.learn

import kotlinx.serialization.Serializable

/** Content files are in app/src/main/assets/learn (JSON files), so a teacher can read and review them. */

@Serializable
data class LetterForms(val isolated: String, val initial: String, val medial: String, val ending: String)

@Serializable
data class Letter(
    val order: Int,
    val char: String,
    /** Arabic name, for example باء. */
    val name: String,
    val transliteration: String,
    /** Plain-words description of the sound, for English speakers. */
    val sound: String,
    val forms: LetterForms,
    val joinsForward: Boolean,
)

@Serializable
data class LettersUnit(
    val id: Int,
    val title: String,
    val summary: String,
    val status: String,
    val intro: List<String>,
    val letters: List<Letter>,
)

@Serializable
data class LessonItem(val arabic: String? = null, val title: String, val text: String)

@Serializable
data class LessonSection(val heading: String, val body: List<String> = emptyList(), val items: List<LessonItem> = emptyList())

/** Used by units 2 and 3: plain sections of text with Arabic examples. */
@Serializable
data class LessonUnit(
    val id: Int,
    val title: String,
    val summary: String,
    val status: String,
    val intro: List<String>,
    val sections: List<LessonSection>,
)

@Serializable
data class Word(
    val order: Int,
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    /** Very short meaning used in quizzes. Every word has a different one. */
    val quizMeaning: String,
    /** Root letters separated by spaces, or null when the word has no root to show. */
    val root: String? = null,
    val partOfSpeech: String,
    /** Example ayah as "surah:ayah". Only the reference is stored; the text is read from the Tanzil data. */
    val ayah: String,
    val note: String? = null,
) {
    val surahNumber: Int get() = ayah.substringBefore(':').toInt()
    val ayahNumber: Int get() = ayah.substringAfter(':').toInt()
}

@Serializable
data class WordsUnit(
    val id: Int,
    val title: String,
    val summary: String,
    val status: String,
    val intro: List<String>,
    val words: List<Word>,
)

@Serializable
data class QuizOption(val text: String, val correct: Boolean)

@Serializable
data class Question(
    val id: String,
    val unit: Int,
    val kind: String,
    val prompt: String,
    val promptArabic: String? = null,
    val options: List<QuizOption>,
) {
    val correctText: String get() = options.single { it.correct }.text
}

@Serializable
data class QuizFile(val questions: List<Question>)

data class UnitHeader(val id: Int, val title: String, val summary: String, val status: String)

/** Everything the Learn tab shows. */
class LearnContent(
    val letters: LettersUnit,
    val sounds: LessonUnit,
    val marks: LessonUnit,
    val words: WordsUnit,
    val questions: List<Question>,
) {
    val headers: List<UnitHeader> = listOf(
        UnitHeader(letters.id, letters.title, letters.summary, letters.status),
        UnitHeader(sounds.id, sounds.title, sounds.summary, sounds.status),
        UnitHeader(marks.id, marks.title, marks.summary, marks.status),
        UnitHeader(words.id, words.title, words.summary, words.status),
    )

    fun questionsFor(unit: Int): List<Question> = questions.filter { it.unit == unit }
}
