package com.victorious.akbaracademy.alerts

import com.victorious.akbaracademy.prayer.TimeName

/** Resolves an explicit per-prayer selection. Null preserves the existing system channel. */
internal object AdhanRouting {
    fun trackFor(
        prayer: TimeName,
        leadMinutes: Int,
        enabled: Set<TimeName>,
        notificationsAllowed: Boolean,
        selected: Map<TimeName, String>,
        catalog: List<AdhanTrack>,
    ): AdhanTrack? {
        if (leadMinutes != 0 || !prayer.isPrayer || prayer !in enabled || !notificationsAllowed) return null
        val id = selected[prayer] ?: return null
        val kind = if (prayer == TimeName.FAJR) AdhanKind.FAJR else AdhanKind.STANDARD
        return catalog.singleOrNull { it.id == id && it.kind == kind }
    }
}
