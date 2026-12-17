package com.victorious.akbaracademy.learn

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Reference links are not permission to reproduce or a teacher's approval. */
@Serializable
data class PrayerGuideReference(val id: String, val title: String, val detail: String, val url: String)

@Serializable
data class PrayerGuideTopic(
    val id: String,
    val title: String,
    val arabic: String,
    val referenceIds: List<String>,
)

@Serializable
data class PrayerGuideModule(val id: String, val title: String, val subtitle: String, val topics: List<String>)

/** A future teacher-authored lesson must include precise citations, reuse clearance and review attribution. */
@Serializable
data class PrayerGuideLesson(
    val moduleId: String,
    val topicId: String,
    val body: String,
    val arabicRecitation: String? = null,
    val transliteration: String? = null,
    val citation: String,
    val reuseClearance: String,
    val author: String,
    val reviewer: String,
    val reviewedOn: String,
) {
    val isComplete: Boolean
        get() = listOf(body, citation, reuseClearance, author, reviewer, reviewedOn).all { it.isNotBlank() }
}

@Serializable
data class PrayerGuide(
    val sources: List<PrayerGuideReference>,
    val topics: List<PrayerGuideTopic>,
    val modules: List<PrayerGuideModule>,
    val lessons: List<PrayerGuideLesson> = emptyList(),
) {
    fun topic(id: String) = topics.first { it.id == id }

    // An incomplete record cannot render instructional text. Completion fields are a
    // technical gate, not a substitute for actual qualified human review.
    fun lesson(moduleId: String, topicId: String) =
        lessons.firstOrNull { it.moduleId == moduleId && it.topicId == topicId && it.isComplete }
}

object PrayerGuideAssets {
    const val PATH = "prayer_guide/guide.json"
    private val json = Json { ignoreUnknownKeys = false }

    fun parse(text: String): PrayerGuide {
        val guide = json.decodeFromString(PrayerGuide.serializer(), text)
        require(guide.sources.isNotEmpty() && guide.modules.isNotEmpty())
        require(guide.sources.map { it.id }.distinct().size == guide.sources.size)
        require(guide.topics.map { it.id }.distinct().size == guide.topics.size)
        require(guide.modules.map { it.id }.distinct().size == guide.modules.size)
        require(guide.sources.all { it.url.startsWith("https://") && it.title.isNotBlank() })
        val topicIds = guide.topics.map { it.id }.toSet()
        val sourceIds = guide.sources.map { it.id }.toSet()
        require(guide.topics.all { it.referenceIds.isNotEmpty() && it.referenceIds.all(sourceIds::contains) })
        require(guide.modules.all { it.topics.isNotEmpty() && it.topics.distinct().size == it.topics.size && it.topics.all(topicIds::contains) })
        require(guide.lessons.map { it.moduleId to it.topicId }.distinct().size == guide.lessons.size)
        require(guide.lessons.all { lesson ->
            guide.modules.any { it.id == lesson.moduleId && lesson.topicId in it.topics }
        })
        return guide
    }

    suspend fun load(context: Context): PrayerGuide = withContext(Dispatchers.IO) {
        parse(context.assets.open(PATH).bufferedReader(Charsets.UTF_8).use { it.readText() })
    }
}
