package com.victorious.akbaracademy.prayer

import java.time.Instant
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

/** Time zones the user can pick for a place typed in by hand. The list comes from the phone's own tz database (offline). */
object TimeZoneOptions {
    val all: List<String> by lazy {
        ZoneId.getAvailableZoneIds()
            .filter { it.contains('/') && !it.startsWith("Etc/") && !it.startsWith("SystemV/") && !it.startsWith("US/") }
            .sorted()
    }

    /** Case-insensitive match on the zone name, ignoring _ vs space. */
    fun search(query: String, limit: Int = 8, source: List<String> = all): List<String> {
        val q = query.trim().lowercase().replace(' ', '_')
        if (q.isEmpty()) return emptyList()
        return source.filter { it.lowercase().contains(q) }.take(limit)
    }

    fun label(id: String, at: Instant = Instant.now()): String {
        val zone = runCatching { ZoneId.of(id) }.getOrNull() ?: return id
        val offset = zone.rules.getOffset(at).id.let { if (it == "Z") "+00:00" else it }
        return "${id.replace('_', ' ')} (UTC$offset)"
    }

    fun parse(id: String?): ZoneId? = id?.let { runCatching { ZoneId.of(it) }.getOrNull() }

    fun deviceName(): String = ZoneId.systemDefault().getDisplayName(TextStyle.FULL, Locale.getDefault())
}
