package com.victorious.akbaracademy.learn

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

object MedinaAssets {
    const val DIR = "medina"
    const val GUIDE = "guide.json"
    const val SADL = "sadl.json"
    const val SOURCES = "sources.json"
    const val TEXT_DIR = "sources"

    private val json = Json { ignoreUnknownKeys = false }

    /** Pure parsing, so unit tests can run it on the files without a phone. [readText] reads a file from sources/. */
    fun parse(guide: String, sadl: String, sources: String, readText: (String) -> String): MedinaContent {
        val items = json.decodeFromString(SourceFile.serializer(), sources).sources
        return MedinaContent(
            guide = json.decodeFromString(MedinaGuide.serializer(), guide),
            sadl = json.decodeFromString(SadlPage.serializer(), sadl),
            sources = items.associateBy { it.id },
            texts = items.filter { !it.isPending && it.file != null }.associate { it.id to readText(it.file!!) },
        )
    }

    suspend fun load(context: Context): MedinaContent = withContext(Dispatchers.IO) {
        fun read(path: String) = context.assets.open("$DIR/$path").use { it.readBytes().toString(Charsets.UTF_8) }
        parse(read(GUIDE), read(SADL), read(SOURCES)) { read("$TEXT_DIR/$it") }
    }
}
