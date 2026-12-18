package com.victorious.akbaracademy.alerts

import java.io.InputStream
import java.security.MessageDigest

internal enum class AdhanKind { STANDARD, FAJR }

internal data class AdhanTrack(
    val id: String,
    val name: String,
    val credit: String,
    val license: String,
    val sha256: String,
    val kind: AdhanKind,
) {
    val assetPath get() = "adhan/$id.ogg"

    fun matches(input: InputStream): Boolean {
        val hash = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            if (total > MAX_TRACK_BYTES) return false
            hash.update(buffer, 0, count)
        }
        return total > 0 && hash.digest().joinToString("") { "%02x".format(it.toInt() and 255) } == sha256
    }

    private companion object {
        const val MAX_TRACK_BYTES = 5 * 1024 * 1024
    }
}

/** Only a complete, reviewed, packaged set can appear in Settings. */
internal object AdhanCatalog {
    const val ASSET = "adhan/catalog.tsv"
    private val slug = Regex("[a-z][a-z0-9_]{0,31}")
    private val digest = Regex("[a-f0-9]{64}")
    private val licenses = setOf("CC0-1.0", "CC-BY-3.0", "CC-BY-4.0", "CC-BY-SA-4.0")

    fun parse(lines: List<String>): List<AdhanTrack> {
        if (lines.size != 5) return emptyList()
        val tracks = lines.map { line ->
            val fields = line.split('\t')
            if (fields.size != 6) return emptyList()
            val (id, name, credit, license, sha256) = fields
            if (!slug.matches(id) || name.isBlank() || name.length > 80 ||
                credit.isBlank() || credit.length > 160 || license !in licenses || !digest.matches(sha256)
            ) return emptyList()
            val kind = AdhanKind.entries.firstOrNull { it.name == fields[5] } ?: return emptyList()
            AdhanTrack(id, name, credit, license, sha256, kind)
        }
        if (tracks.map { it.id }.toSet().size != 5 || tracks.map { it.sha256 }.toSet().size != 5 ||
            tracks.map { it.name.lowercase() }.toSet().size != 5
        ) return emptyList()
        if (AdhanKind.entries.any { kind -> tracks.none { it.kind == kind } }) return emptyList()
        return tracks
    }
}
