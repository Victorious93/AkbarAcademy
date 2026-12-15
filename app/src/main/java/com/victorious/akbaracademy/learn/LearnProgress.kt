package com.victorious.akbaracademy.learn

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.learnStore: DataStore<Preferences> by preferencesDataStore(name = "akbar_learn")

data class UnitProgress(
    val lessonViewed: Boolean = false,
    val attempts: Int = 0,
    val bestPercent: Int = 0,
    val lastPercent: Int = 0,
) {
    val quizTaken: Boolean get() = attempts > 0

    fun afterQuiz(percent: Int): UnitProgress =
        copy(attempts = attempts + 1, bestPercent = maxOf(bestPercent, percent), lastPercent = percent)
}

/** Lesson and quiz progress, saved on the phone only (DataStore). */
class LearnProgressRepository(private val context: Context) {
    private fun viewed(unit: Int) = booleanPreferencesKey("u${unit}_viewed")
    private fun attempts(unit: Int) = intPreferencesKey("u${unit}_attempts")
    private fun best(unit: Int) = intPreferencesKey("u${unit}_best")
    private fun last(unit: Int) = intPreferencesKey("u${unit}_last")

    val progress: Flow<Map<Int, UnitProgress>> = context.learnStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { p ->
            (1..UNITS).associateWith { u ->
                UnitProgress(
                    lessonViewed = p[viewed(u)] ?: false,
                    attempts = p[attempts(u)] ?: 0,
                    bestPercent = p[best(u)] ?: 0,
                    lastPercent = p[last(u)] ?: 0,
                )
            }
        }

    suspend fun markViewed(unit: Int) {
        context.learnStore.edit { it[viewed(unit)] = true }
    }

    suspend fun recordQuiz(unit: Int, percent: Int) {
        context.learnStore.edit {
            val now = UnitProgress(
                attempts = it[attempts(unit)] ?: 0,
                bestPercent = it[best(unit)] ?: 0,
            ).afterQuiz(percent.coerceIn(0, 100))
            it[attempts(unit)] = now.attempts
            it[best(unit)] = now.bestPercent
            it[last(unit)] = now.lastPercent
        }
    }

    companion object {
        const val UNITS = 4
    }
}
