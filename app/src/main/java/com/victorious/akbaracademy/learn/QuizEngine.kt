package com.victorious.akbaracademy.learn

import kotlin.random.Random

object QuizEngine {
    const val QUESTIONS_PER_QUIZ = 10

    /** A fresh quiz: up to [count] different questions from this unit, with the answer choices shuffled. */
    fun draw(pool: List<Question>, unit: Int, count: Int = QUESTIONS_PER_QUIZ, random: Random = Random.Default): List<Question> =
        pool.filter { it.unit == unit }
            .shuffled(random)
            .take(count)
            .map { it.copy(options = it.options.shuffled(random)) }

    fun percent(correct: Int, total: Int): Int = if (total <= 0) 0 else (correct * 100) / total
}
