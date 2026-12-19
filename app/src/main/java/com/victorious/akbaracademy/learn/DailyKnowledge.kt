package com.victorious.akbaracademy.learn

import java.time.LocalDate

internal data class DailyAyah(val surah: Int, val ayah: Int)

internal object DailyKnowledge {
    private val verses = listOf(DailyAyah(2, 153), DailyAyah(20, 114), DailyAyah(49, 13), DailyAyah(94, 5), DailyAyah(103, 3))
    private val reports = listOf("abu_humayd", "man_who_prayed_badly")

    private fun <T> select(day: LocalDate, entries: List<T>): T =
        entries[Math.floorMod(day.toEpochDay(), entries.size.toLong()).toInt()]

    fun ayah(day: LocalDate): DailyAyah = select(day, verses)

    fun hadith(day: LocalDate): String = select(day, reports)
}
