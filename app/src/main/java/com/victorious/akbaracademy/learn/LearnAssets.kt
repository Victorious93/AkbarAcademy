package com.victorious.akbaracademy.learn

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

object LearnAssets {
    const val DIR = "learn"
    const val LETTERS = "unit1_letters.json"
    const val SOUNDS = "unit2_sounds.json"
    const val MARKS = "unit3_marks.json"
    const val WORDS = "unit4_words.json"
    const val QUIZZES = "quizzes.json"

    private val json = Json { ignoreUnknownKeys = false }

    /** Pure parsing, so unit tests can run it on the files without a phone. */
    fun parse(letters: String, sounds: String, marks: String, words: String, quizzes: String): LearnContent =
        LearnContent(
            letters = json.decodeFromString(LettersUnit.serializer(), letters),
            sounds = json.decodeFromString(LessonUnit.serializer(), sounds),
            marks = json.decodeFromString(LessonUnit.serializer(), marks),
            words = json.decodeFromString(WordsUnit.serializer(), words),
            questions = json.decodeFromString(QuizFile.serializer(), quizzes).questions,
        )

    suspend fun load(context: Context): LearnContent = withContext(Dispatchers.IO) {
        fun read(name: String) = context.assets.open("$DIR/$name").use { it.readBytes().toString(Charsets.UTF_8) }
        parse(read(LETTERS), read(SOUNDS), read(MARKS), read(WORDS), read(QUIZZES))
    }
}
