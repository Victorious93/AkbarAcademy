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
        return AdhanSelection.find(prayer, selected[prayer], catalog)
    }
}
