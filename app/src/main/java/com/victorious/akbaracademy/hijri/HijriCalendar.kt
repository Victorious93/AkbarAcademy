package com.victorious.akbaracademy.hijri

import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

/**
 * Hijri date from java.time HijrahDate (Umm al-Qura calendar tables).
 * This is calculated, not sighted. Local moon sighting can differ by a day or so,
 * so the user can shift it with an offset in Settings.
 */
object HijriCalendar {
    private val monthsEnglish = listOf(
        "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani", "Jumada al-Ula", "Jumada al-Akhirah",
        "Rajab", "Shaban", "Ramadan", "Shawwal", "Dhu al-Qadah", "Dhu al-Hijjah",
    )
    private val monthsArabic = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة",
    )

    data class Hijri(val day: Int, val month: Int, val year: Int) {
        val english: String get() = "$day ${monthsEnglish[month - 1]} $year AH"
        val arabic: String get() = "$day ${monthsArabic[month - 1]} $year هـ"
    }

    const val MIN_OFFSET = -2
    const val MAX_OFFSET = 2

    fun from(date: LocalDate, offsetDays: Int = 0): Hijri {
        val h = HijrahDate.from(date.plusDays(offsetDays.coerceIn(MIN_OFFSET, MAX_OFFSET).toLong()))
        return Hijri(
            day = h.get(ChronoField.DAY_OF_MONTH),
            month = h.get(ChronoField.MONTH_OF_YEAR),
            year = h.get(ChronoField.YEAR),
        )
    }
}
