package com.victorious.akbaracademy.learn

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizEngineTest {
    private fun q(id: Int, unit: Int) = Question(
        id = "u$unit-$id", unit = unit, kind = "t", prompt = "p$id",
        options = listOf(QuizOption("a", true), QuizOption("b", false), QuizOption("c", false), QuizOption("d", false)),
    )

    private val pool = (1..25).map { q(it, 1) } + (1..12).map { q(it, 2) }

    @Test
    fun drawsTenDifferentQuestionsOfTheRightUnit() {
        val quiz = QuizEngine.draw(pool, 1, random = Random(7))
        assertEquals(10, quiz.size)
        assertEquals(10, quiz.map { it.id }.toSet().size)
        assertTrue(quiz.all { it.unit == 1 })
    }

    @Test
    fun smallPoolGivesAllQuestionsAndKeepsOneCorrectOption() {
        val quiz = QuizEngine.draw(pool.filter { it.unit == 2 }.take(4), 2, random = Random(1))
        assertEquals(4, quiz.size)
        quiz.forEach { assertEquals(1, it.options.count { o -> o.correct }); assertEquals("a", it.correctText) }
    }

    @Test
    fun sameSeedGivesSameQuizAndDifferentSeedDiffers() {
        val a = QuizEngine.draw(pool, 1, random = Random(3)).map { it.id }
        assertEquals(a, QuizEngine.draw(pool, 1, random = Random(3)).map { it.id })
        assertNotEquals(a, QuizEngine.draw(pool, 1, random = Random(4)).map { it.id })
    }

    @Test
    fun percentIsWholeNumberAndSafeForZero() {
        assertEquals(70, QuizEngine.percent(7, 10))
        assertEquals(100, QuizEngine.percent(10, 10))
        assertEquals(33, QuizEngine.percent(1, 3))
        assertEquals(0, QuizEngine.percent(0, 0))
    }

    @Test
    fun progressKeepsBestScoreAndCountsTries() {
        val p = UnitProgress().afterQuiz(80).afterQuiz(50)
        assertEquals(2, p.attempts)
        assertEquals(80, p.bestPercent)
        assertEquals(50, p.lastPercent)
        assertTrue(p.quizTaken)
        assertTrue(!UnitProgress().quizTaken)
    }
}
