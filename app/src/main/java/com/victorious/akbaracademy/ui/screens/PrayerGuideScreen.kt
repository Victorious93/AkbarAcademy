package com.victorious.akbaracademy.ui.screens

import com.victorious.akbaracademy.quran.QuranBook
import com.victorious.akbaracademy.learn.MedinaContent
import androidx.compose.runtime.key
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.victorious.akbaracademy.learn.PrayerGuide
import com.victorious.akbaracademy.learn.PrayerGuideAssets
import com.victorious.akbaracademy.learn.PrayerGuideReference
import com.victorious.akbaracademy.ui.theme.Cyan
import com.victorious.akbaracademy.ui.theme.Muted
import com.victorious.akbaracademy.ui.theme.NeonGreen
import com.victorious.akbaracademy.ui.theme.Night
import com.victorious.akbaracademy.ui.theme.TextBright

@Composable
fun PrayerGuideEntryCard(onOpen: () -> Unit) {
    NightCard {
        Text("How to pray", color = NeonGreen, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Maliki school • Five daily prayers", color = TextBright)
        Text("Study Quran passages and Arabic reports offline. Prayer instructions await teacher review.", color = Cyan, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(10.dp))
        Button(onClick = onOpen, colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Night)) {
            Text("Open prayer guide")
        }
    }
}

@Composable
fun PrayerGuideScreen(book: QuranBook?, medina: MedinaContent?, onExit: () -> Unit) {
    val context = LocalContext.current
    val loaded by produceState<Result<PrayerGuide>?>(initialValue = null, context) {
        value = runCatching { PrayerGuideAssets.load(context) }
    }
    var moduleId by rememberSaveable { mutableStateOf<String?>(null) }
    var step by rememberSaveable { mutableStateOf<Int?>(null) }
    val guide = loaded?.getOrNull()
    val module = guide?.modules?.firstOrNull { it.id == moduleId }
    fun back() {
        when {
            step != null -> step = null
            moduleId != null -> moduleId = null
            else -> onExit()
        }
    }
    BackHandler { back() }

    if (guide == null) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            TextButton(onClick = onExit) { Text("‹ Back to Learn", color = Cyan) }
            if (loaded == null) CircularProgressIndicator(color = Cyan)
            else Text("The prayer guide could not be loaded.", color = Cyan)
        }
        return
    }

    val selectedStep = step
    val topic = if (module != null && selectedStep != null) module.topics.getOrNull(selectedStep)?.let(guide::topic) else null
    key(moduleId, step) {
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            TextButton(onClick = { back() }) {
                Text(if (moduleId == null) "‹ Back to Learn" else if (step == null) "‹ All lessons" else "‹ Lesson topics", color = Cyan)
            }
            Text(module?.title ?: "How to pray", color = NeonGreen, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Maliki school", color = Muted)
        }
        if (module == null) {
            item {
                NightCard {
                    SectionTitle("Study outline")
                    Text("Choose a lesson below. The in-app guide is not a complete prayer instruction manual yet. A qualified Maliki teacher must author and approve the instructions and illustrations before they are published.", color = Cyan)
                }
            }
            items(guide.modules, key = { it.id }) { entry ->
                NightCard {
                    SectionTitle(entry.title)
                    Text(entry.subtitle, color = TextBright)
                    val count = entry.topics.count { guide.lesson(entry.id, it) != null }
                    if (count > 0) Text("$count reviewed lessons", color = Muted)
                    OutlinedButton(onClick = { moduleId = entry.id; step = null }) { Text("Browse topics", color = Cyan) }
                }
            }
            item { SectionTitle("Read the original references") }
            items(guide.sources, key = { it.id }) { ReferenceCard(it) }
        } else if (topic == null) {
            item {
                Text("Choose a topic to study. This index does not specify prayer order.", color = Cyan)
                PrayerReading(module.id, guide.sources.first { it.id == "risala" })
            }
            items(module.topics, key = { it }) { id ->
                val t = guide.topic(id)
                NightCard {
                    SectionTitle(t.title)
                    Text(t.arabic, fontFamily = AmiriQuran, fontSize = 28.sp, color = TextBright)
                    Text(if (guide.lesson(module.id, id) == null) "Awaiting teacher's instruction" else "Lesson available", color = Muted)
                    OutlinedButton(onClick = { step = module.topics.indexOf(id) }) { Text("Open topic", color = Cyan) }
                }
            }
        } else {
            val lesson = guide.lesson(module.id, topic.id)
            item {
                NightCard {
                    SectionTitle(topic.title)
                    Text(topic.arabic, fontFamily = AmiriQuran, fontSize = 32.sp, color = NeonGreen)
                    if (lesson == null) {
                        Text("Awaiting teacher's instruction", color = Cyan, fontWeight = FontWeight.SemiBold)
                        Text("Use these study materials with a Maliki teacher.", color = TextBright)
                    } else {
                        Text(lesson.body, color = TextBright)
                        lesson.arabicRecitation?.let { Text(it, fontFamily = AmiriQuran, fontSize = 28.sp, color = TextBright) }
                        lesson.transliteration?.let { Text(it, color = TextBright) }
                        Spacer(Modifier.height(8.dp))
                        Text("Source: ${lesson.citation}", color = Cyan)
                        Text("Author: ${lesson.author} • Reviewer: ${lesson.reviewer} • ${lesson.reviewedOn}", color = Muted)
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { step = selectedStep!! - 1 }, enabled = selectedStep!! > 0) { Text("Previous") }
                    Text("${selectedStep!! + 1}/${module.topics.size}", color = Muted)
                    OutlinedButton(onClick = { step = selectedStep!! + 1 }, enabled = selectedStep!! < module.topics.lastIndex) { Text("Next") }
                }
            }
            item { StudyMaterial(topic.id, book, medina) }
            items(guide.sources.filter { it.id in topic.referenceIds }, key = { it.id }) { ReferenceCard(it) }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
    }
}

@Composable
private fun ReferenceCard(reference: PrayerGuideReference) {
    val uriHandler = LocalUriHandler.current
    var failed by rememberSaveable(reference.id) { mutableStateOf(false) }
    NightCard {
        SectionTitle(reference.title)
        Text(reference.detail, color = TextBright)
        Text("Opens an external browser; internet required.", color = Muted, style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = {
            failed = runCatching { uriHandler.openUri(reference.url) }.isFailure
        }) { Text("Read source", color = Cyan) }
        if (failed) Text("No browser could open this source.", color = Cyan)
    }
}
