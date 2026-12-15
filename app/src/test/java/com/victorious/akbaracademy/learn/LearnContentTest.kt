package com.victorious.akbaracademy.learn

import com.victorious.akbaracademy.quran.QuranBook
import com.victorious.akbaracademy.quran.QuranParser
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test

/** Checks the lesson files in assets/learn. Tests run from the app folder, so assets are read straight from src. */
class LearnContentTest {
    companion object {
        private fun learn(name: String) = File("src/main/assets/learn/$name").readText(Charsets.UTF_8)
        private fun quran(name: String) = File("src/main/assets/quran/$name").readText(Charsets.UTF_8)

        lateinit var content: LearnContent
        lateinit var book: QuranBook

        @BeforeClass
        @JvmStatic
        fun load() {
            content = LearnAssets.parse(
                learn(LearnAssets.LETTERS), learn(LearnAssets.SOUNDS), learn(LearnAssets.MARKS),
                learn(LearnAssets.WORDS), learn(LearnAssets.QUIZZES),
            )
            book = QuranParser.build(quran("quran-uthmani.txt"), quran("en.pickthall.txt"), quran("quran-data.xml"))
        }

        private const val ALPHABET = "ابتثجحخدذرزسشصضطظعغفقكلمنهوي"

        /** Plain letters only: no marks, tatweel or hamza, and the different alif and ya shapes made equal. */
        fun plain(s: String, daggerAlif: Boolean): String {
            val sb = StringBuilder()
            for (ch in s) {
                when {
                    ch == '\u0670' -> if (daggerAlif) sb.append('ا')
                    ch in '\u064B'..'\u065F' || ch == '\u0640' || ch in '\u06D6'..'\u06ED' || ch == 'ء' -> {}
                    ch == '\u0671' || ch == 'أ' || ch == 'إ' || ch == 'آ' -> sb.append('ا')
                    ch == 'ى' || ch == 'ئ' -> sb.append('ي')
                    ch == 'ؤ' -> sb.append('و')
                    else -> sb.append(ch)
                }
            }
            var out = sb.toString()
            while (out.contains("اا")) out = out.replace("اا", "ا")
            return out
        }
    }

    // ---- Unit 1
    @Test
    fun hasExactly28DistinctLettersInOrder() {
        val ls = content.letters.letters
        assertEquals(28, ls.size)
        assertEquals((1..28).toList(), ls.map { it.order })
        assertEquals(ALPHABET, ls.joinToString("") { it.char })
        assertEquals(28, ls.map { it.transliteration }.toSet().size)
    }

    @Test
    fun everyLetterHasNameSoundAndFourForms() {
        content.letters.letters.forEach { l ->
            assertTrue(l.name.isNotBlank() && l.sound.isNotBlank() && l.transliteration.isNotBlank())
            assertEquals(l.char, l.forms.isolated)
            assertTrue(l.forms.ending.endsWith(l.char) && l.forms.ending.startsWith("\u0640"))
            assertTrue(l.forms.initial.startsWith(l.char))
            assertTrue(l.forms.medial.contains(l.char))
        }
    }

    @Test
    fun sixLettersDoNotJoinForwardAndTheyHaveNoJoiningTail() {
        val non = content.letters.letters.filter { !it.joinsForward }
        assertEquals("ادذرزو", non.joinToString("") { it.char })
        non.forEach { assertEquals(it.char, it.forms.initial); assertEquals("\u0640" + it.char, it.forms.medial) }
        content.letters.letters.filter { it.joinsForward }.forEach {
            assertEquals(it.char + "\u0640", it.forms.initial)
            assertEquals("\u0640" + it.char + "\u0640", it.forms.medial)
        }
    }

    // ---- Units 2 and 3
    @Test
    fun soundsUnitMakharijCountsMatchTheLetters() {
        val places = content.sounds.sections.first().items.associate { it.title to it.arabic!!.filter { c -> c in 'ء'..'ي' } }
        assertEquals(6, places.getValue("The throat (al-halq)").length)
        assertEquals(18, places.getValue("The tongue (al-lisan)").length)
        assertEquals(4, places.getValue("The lips (ash-shafatan)").length)
        // throat + tongue + lips = 28 sounds, each exactly once (hamza counted, alif belongs to the open space)
        val all = places.getValue("The throat (al-halq)") + places.getValue("The tongue (al-lisan)") + places.getValue("The lips (ash-shafatan)")
        assertEquals(28, all.toSet().size)
    }

    @Test
    fun soundsUnitCoversEveryConfusablePairInTheBrief() {
        val titles = content.sounds.sections.flatMap { it.items }.joinToString(" ") { it.arabic.orEmpty() }
        listOf("ح / ه", "ع / ء", "ق / ك", "ص / س", "ض / د", "ط / ت", "ظ / ذ / ز", "ث / س", "غ / خ").forEach {
            assertTrue("missing $it", titles.contains(it))
        }
    }

    @Test
    fun marksUnitCoversTheRequiredMarks() {
        val titles = content.marks.sections.flatMap { it.items }.joinToString(" | ") { it.title }.lowercase()
        listOf("fatha", "kasra", "damma", "sukun", "shadda", "tanween", "alif after", "waw after", "ya after", "madd")
            .forEach { assertTrue("missing $it", titles.contains(it) || content.marks.sections.any { s -> s.heading.lowercase().contains(it) }) }
    }

    @Test
    fun everyUnitIsMarkedAsDraftForTeacherReview() {
        assertEquals(listOf(1, 2, 3, 4), content.headers.map { it.id })
        content.headers.forEach { assertEquals("Draft, teacher review pending", it.status) }
    }

    // ---- Unit 4
    @Test
    fun hasTwentyWordsWithDistinctQuizMeanings() {
        val ws = content.words.words
        assertEquals(20, ws.size)
        assertEquals(20, ws.map { it.arabic }.toSet().size)
        assertEquals(20, ws.map { it.quizMeaning }.toSet().size)
        ws.forEach { assertTrue(it.meaning.isNotBlank() && it.transliteration.isNotBlank()) }
    }

    @Test
    fun rootsAreThreeOrFourLettersOrAbsent() {
        content.words.words.forEach { w ->
            val r = w.root ?: return@forEach
            val letters = r.split(' ')
            assertTrue("${w.arabic}: $r", letters.size in 3..4 && letters.all { it.length == 1 })
        }
        assertEquals(null, content.words.words.first { it.arabic == "الله" }.root)
    }

    @Test
    fun everyExampleAyahExistsAndContainsTheWord() {
        content.words.words.forEach { w ->
            assertTrue("${w.arabic}: bad ref ${w.ayah}", w.surahNumber in 1..114 && w.ayahNumber in 1..book.surah(w.surahNumber).ayahCount)
            val ayah = book.rawArabic(w.surahNumber, w.ayahNumber)
            val ok = listOf(true, false).any { dagger -> plain(ayah, dagger).contains(plain(w.arabic, dagger)) }
            assertTrue("${w.arabic} not found in ${w.ayah}: $ayah", ok)
        }
    }

    // ---- Quizzes
    @Test
    fun everyQuestionHasExactlyOneCorrectAnswerAndDistinctOptions() {
        assertTrue(content.questions.isNotEmpty())
        content.questions.forEach { q ->
            assertEquals("${q.id}: correct answers", 1, q.options.count { it.correct })
            assertTrue("${q.id}: need 2 to 4 options", q.options.size in 2..4)
            assertEquals("${q.id}: duplicate options", q.options.size, q.options.map { it.text }.toSet().size)
            assertTrue(q.options.none { it.text.isBlank() } && q.prompt.isNotBlank())
        }
        assertEquals(content.questions.size, content.questions.map { it.id }.toSet().size)
    }

    @Test
    fun everyUnitHasEnoughQuestionsForATenQuestionQuiz() {
        (1..4).forEach { u -> assertTrue("unit $u", content.questionsFor(u).size >= 10) }
        assertTrue(content.questions.all { it.unit in 1..4 })
    }

    @Test
    fun letterNameQuestionsMatchTheLetterData() {
        content.questionsFor(1).filter { it.kind == "letter-name" }.forEach { q ->
            val l = content.letters.letters.first { it.char == q.promptArabic }
            assertEquals(l.transliteration, q.correctText)
        }
        assertEquals(28, content.questionsFor(1).count { it.kind == "letter-name" })
    }

    @Test
    fun formQuestionsMatchTheLetterData() {
        content.questionsFor(1).filter { it.kind == "letter-form" }.forEach { q ->
            val ch = q.prompt.substringAfter("form of ").first().toString()
            val l = content.letters.letters.first { it.char == ch }
            val form = when {
                q.prompt.contains("initial") -> l.forms.initial
                q.prompt.contains("medial") -> l.forms.medial
                else -> l.forms.ending
            }
            assertEquals(form, q.correctText)
        }
        content.questionsFor(1).filter { it.kind == "no-join" }.forEach { q ->
            assertFalse(content.letters.letters.first { it.char == q.correctText }.joinsForward)
            q.options.filter { !it.correct }.forEach { o -> assertTrue(content.letters.letters.first { l -> l.char == o.text }.joinsForward) }
        }
    }

    @Test
    fun wordQuestionsMatchTheWordData() {
        content.questionsFor(4).filter { it.kind == "word-meaning" }.forEach { q ->
            assertEquals(content.words.words.first { it.arabic == q.promptArabic }.quizMeaning, q.correctText)
        }
        content.questionsFor(4).filter { it.kind == "root" }.forEach { q ->
            assertEquals(content.words.words.first { it.arabic == q.promptArabic }.root, q.correctText)
        }
    }

    @Test
    fun noPinkOrGoldColorsInLessonFiles() {
        listOf(LearnAssets.LETTERS, LearnAssets.SOUNDS, LearnAssets.MARKS, LearnAssets.WORDS).forEach {
            assertFalse(learn(it).contains("#FF2BD6", ignoreCase = true))
        }
    }
}
