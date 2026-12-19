package com.victorious.akbaracademy.alerts

import com.victorious.akbaracademy.prayer.TimeName

/** An opt-in applies only to this prayer and these exact recording bytes. */
internal object AdhanSelection {
    private val id = Regex("[a-z][a-z0-9_]{0,31}")
    private val digest = Regex("[a-f0-9]{64}")

    fun bind(prayer: TimeName, track: AdhanTrack): String? {
        if (!prayer.isPrayer || !id.matches(track.id) || !digest.matches(track.sha256)) return null
        val kind = if (prayer == TimeName.FAJR) AdhanKind.FAJR else AdhanKind.STANDARD
        return if (kind == track.kind) "${prayer.name}:${track.id}:${track.sha256}" else null
    }

    fun find(prayer: TimeName, saved: String?, catalog: List<AdhanTrack>): AdhanTrack? =
        saved?.let { key -> catalog.singleOrNull { bind(prayer, it) == key } }
}
