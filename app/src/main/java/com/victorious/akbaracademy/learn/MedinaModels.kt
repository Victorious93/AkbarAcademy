package com.victorious.akbaracademy.learn

import kotlinx.serialization.Serializable

/**
 * The "amal of Medina" guide and the sadl evidence page (Learn tab).
 *
 * Rules for this content (see docs/CONTENT_REVIEW.md):
 * - Source texts are bundled word for word, hash-pinned by a unit test, and never edited.
 * - A source that could not be cleared is a "pending" slot that the app shows as "Source pending".
 * - All English on these pages was drafted for the app and carries the label [MedinaText.LABEL].
 */
object MedinaText {
    const val LABEL = "Draft, teacher review pending, not a ruling"
    const val SOURCE_PENDING = "Source pending"
    const val STATUS_INCLUDED = "included"
    const val STATUS_PENDING = "pending"
}

@Serializable
data class GuidePage(
    val id: String,
    val title: String,
    val label: String,
    val paragraphs: List<String>,
    val sourceIds: List<String>,
)

@Serializable
data class Reading(val title: String, val author: String, val details: String)

@Serializable
data class MedinaGuide(
    val title: String,
    val label: String,
    val summary: String,
    val pages: List<GuidePage>,
    val furtherReadingNote: String,
    val furtherReading: List<Reading>,
)

@Serializable
data class SadlPage(
    val title: String,
    val label: String,
    val intro: List<String>,
    val otherViews: String,
    val evidenceIds: List<String>,
)

@Serializable
data class Citation(
    val work: String,
    val author: String,
    val location: String,
    val number: String,
    val edition: String,
    val url: String,
    val revisionUrl: String,
    val license: String,
)

@Serializable
data class SourceItem(
    val id: String,
    val title: String,
    val status: String,
    /** File name in assets/medina/sources, only for included texts. */
    val file: String? = null,
    val citation: Citation? = null,
    /** Why the slot is empty, only for pending items. */
    val pendingReason: String? = null,
    /** Short English note written for the app (covered by the page label). */
    val note: String? = null,
    val translation: String? = null,
) {
    val isPending: Boolean get() = status == MedinaText.STATUS_PENDING

    /** The heading line the app shows above the item. */
    val slotLabel: String get() = if (isPending) MedinaText.SOURCE_PENDING else "Source text, word for word"
}

@Serializable
data class SourceFile(val sources: List<SourceItem>)

data class MedinaContent(
    val guide: MedinaGuide,
    val sadl: SadlPage,
    val sources: Map<String, SourceItem>,
    /** Verbatim Arabic text for each included item, keyed by source id. */
    val texts: Map<String, String>,
) {
    fun source(id: String): SourceItem = sources.getValue(id)
}
