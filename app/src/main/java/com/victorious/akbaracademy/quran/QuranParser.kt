package com.victorious.akbaracademy.quran

/**
 * Reads the bundled Tanzil files. The files are never edited: this code only reads them.
 *
 * Text line format (Tanzil "txt-2"): `surah|ayah|text`. Lines starting with # are the Tanzil notice.
 * Metadata: Tanzil quran-data.xml, one <sura .../> element per line.
 */
object QuranParser {
    const val SURAH_COUNT = 114
    const val AYAH_COUNT = 6236

    /** Returns the ayah lines grouped by surah. Every text is kept exactly as in the file. */
    fun parseVerses(fileText: String): List<List<String>> {
        val bySurah = Array(SURAH_COUNT) { ArrayList<String>() }
        for (line in fileText.split('\n')) {
            if (line.isEmpty() || line.startsWith("#")) continue
            val first = line.indexOf('|')
            val second = line.indexOf('|', first + 1)
            require(first > 0 && second > first) { "Bad line: ${line.take(40)}" }
            val surah = line.substring(0, first).toInt()
            val ayah = line.substring(first + 1, second).toInt()
            require(surah in 1..SURAH_COUNT) { "Bad surah number $surah" }
            val list = bySurah[surah - 1]
            require(ayah == list.size + 1) { "Ayah out of order at $surah:$ayah" }
            list.add(line.substring(second + 1))
        }
        return bySurah.map { it.toList() }
    }

    /** The Tanzil notice at the top (or bottom) of a file, without the leading # marks. */
    fun notice(fileText: String): List<String> =
        fileText.split('\n')
            .filter { it.startsWith("#") }
            .map { it.removePrefix("#").trimEnd() }
            .filter { it.isNotBlank() && !it.trim().all { c -> c == '=' || c == '-' } }

    private val suraTag = Regex("<sura\\s[^>]*/>")
    private val attr = Regex("(\\w+)=\"([^\"]*)\"")

    private fun unescape(s: String) = s.replace("&quot;", "\"").replace("&apos;", "'")
        .replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&")

    fun parseMetadata(xml: String): List<Surah> =
        suraTag.findAll(xml).map { m ->
            val a = attr.findAll(m.value).associate { it.groupValues[1] to unescape(it.groupValues[2]) }
            Surah(
                number = a.getValue("index").toInt(),
                arabicName = a.getValue("name"),
                transliteratedName = a.getValue("tname"),
                englishName = a.getValue("ename"),
                ayahCount = a.getValue("ayas").toInt(),
                type = when (a["type"]) {
                    "Meccan" -> RevelationType.MECCAN
                    "Medinan" -> RevelationType.MEDINAN
                    else -> null
                },
            )
        }.toList()

    /** Joins the three files and checks that they agree (114 surahs, 6236 ayahs, matching counts). */
    fun build(arabicFile: String, englishFile: String, metadataXml: String): QuranBook {
        val surahs = parseMetadata(metadataXml)
        val arabic = parseVerses(arabicFile)
        val english = parseVerses(englishFile)
        check(surahs.size == SURAH_COUNT) { "Expected 114 surahs, found ${surahs.size}" }
        surahs.forEachIndexed { i, s ->
            check(s.number == i + 1) { "Surah list is out of order at ${s.number}" }
            check(arabic[i].size == s.ayahCount) { "Arabic ayah count mismatch in surah ${s.number}" }
            check(english[i].size == s.ayahCount) { "English ayah count mismatch in surah ${s.number}" }
        }
        check(arabic.sumOf { it.size } == AYAH_COUNT) { "Expected 6236 ayahs" }
        return QuranBook(surahs, arabic, english)
    }
}
