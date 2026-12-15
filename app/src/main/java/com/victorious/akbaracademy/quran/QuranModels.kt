package com.victorious.akbaracademy.quran

enum class RevelationType { MECCAN, MEDINAN }

/** One surah, with details from the Tanzil metadata file (quran-data.xml). */
data class Surah(
    val number: Int,
    val arabicName: String,
    val transliteratedName: String,
    val englishName: String,
    val ayahCount: Int,
    val type: RevelationType?,
) {
    /** Surah 9 (at-Tawbah) has no Bismillah before it. Surah 1 has it as its own first ayah. */
    val hasSeparateBismillah: Boolean get() = number != 1 && number != 9
}

/**
 * An ayah as it is shown on screen.
 * [arabic] is the Tanzil text for this ayah. When the Tanzil line starts with the Bismillah,
 * the Bismillah is moved to [bismillah] and [arabic] holds the rest, exactly as Tanzil wrote it.
 */
data class AyahView(
    val surah: Int,
    val number: Int,
    val bismillah: String?,
    val arabic: String,
    val english: String,
)

/** The whole Quran in memory: 114 surahs, 6236 ayahs, Arabic (Tanzil Hafs Uthmani) and Pickthall. */
class QuranBook internal constructor(
    val surahs: List<Surah>,
    private val arabic: List<List<String>>,
    private val english: List<List<String>>,
) {
    /** The Bismillah exactly as Tanzil writes it in al-Fatiha, ayah 1. */
    val bismillah: String get() = arabic[0][0]

    val bismillahEnglish: String get() = english[0][0]

    val totalAyahs: Int get() = arabic.sumOf { it.size }

    fun surah(number: Int): Surah = surahs[number - 1]

    /** The original Tanzil line for this ayah, unchanged. */
    fun rawArabic(surah: Int, ayah: Int): String = arabic[surah - 1][ayah - 1]

    fun rawEnglish(surah: Int, ayah: Int): String = english[surah - 1][ayah - 1]

    /**
     * Length of the Bismillah that Tanzil puts in front of ayah 1 (every surah except 1 and 9), or 0 if none.
     * The prefix is the first four words. It must match the Bismillah of al-Fatiha, except that Tanzil writes
     * the first word of 95:1 and 97:1 with an extra shadda (U+0651); that is accepted too.
     */
    private fun bismillahPrefixLength(surah: Int, raw: String): Int {
        if (surah == 1 || surah == 9) return 0
        val words = raw.split(' ', limit = 5)
        if (words.size < 5) return 0
        val canonical = bismillah.split(' ')
        val sameRest = (1..3).all { words[it] == canonical[it] }
        val firstOk = words[0] == canonical[0] || words[0].replace("\u0651", "") == canonical[0].replace("\u0651", "")
        return if (sameRest && firstOk) raw.length - words[4].length - 1 else 0
    }

    /**
     * The ayah for display. The Bismillah in front of ayah 1 is moved into [AyahView.bismillah] (shown once as
     * the surah heading, written as in al-Fatiha). The Tanzil text of the ayah itself is not touched.
     */
    fun ayah(surah: Int, ayah: Int): AyahView {
        val raw = rawArabic(surah, ayah)
        val cut = if (ayah == 1) bismillahPrefixLength(surah, raw) else 0
        return AyahView(
            surah = surah,
            number = ayah,
            bismillah = if (cut > 0) bismillah else null,
            arabic = if (cut > 0) raw.substring(cut + 1) else raw,
            english = rawEnglish(surah, ayah),
        )
    }

    fun ayahs(surah: Int): List<AyahView> = (1..surah(surah).ayahCount).map { ayah(surah, it) }
}
