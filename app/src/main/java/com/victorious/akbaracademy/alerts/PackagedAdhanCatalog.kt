package com.victorious.akbaracademy.alerts

import android.content.res.AssetManager
import java.io.IOException

/** Shared fail-closed view of the immutable files packaged in this installed app. */
internal object PackagedAdhanCatalog {
    private const val MAX_CATALOG_CHARS = 4096

    fun load(assets: AssetManager): List<AdhanTrack> {
        return try {
            val raw = assets.open(AdhanCatalog.ASSET).bufferedReader().use { reader ->
                val chars = CharArray(MAX_CATALOG_CHARS + 1)
                var length = 0
                while (length < chars.size) {
                    val count = reader.read(chars, length, chars.size - length)
                    if (count <= 0) break
                    length += count
                }
                if (length > MAX_CATALOG_CHARS) return emptyList()
                String(chars, 0, length)
            }
            val entries = AdhanCatalog.parse(raw.reader().readLines())
            entries.takeIf { tracks ->
                tracks.all { track ->
                    assets.openFd(track.assetPath).use { it.length > 0 } &&
                        assets.open(track.assetPath).use(track::matches)
                }
            }.orEmpty()
        } catch (_: IOException) {
            emptyList()
        }
    }
}
