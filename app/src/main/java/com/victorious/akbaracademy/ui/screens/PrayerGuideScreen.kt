package com.victorious.akbaracademy.ui.screens

import com.victorious.akbaracademy.quran.QuranBook
import com.victorious.akbaracademy.learn.MedinaContent
import androidx.compose.runtime.key
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.semantics.Role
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
    var showReferences by rememberSaveable(moduleId, step) { mutableStateOf(false) }
    val heading = topic?.title ?: module?.title ?: "How to pray"
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Column(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            TextButton(onClick = { back() }) {
                Text(if (moduleId == null) "‹ Back to Learn" else if (step == null) "‹ All lessons" else "‹ Lesson topics", color = Cyan)
            }
            Text(heading, color = NeonGreen, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(if (topic == null) "Maliki school" else module?.title.orEmpty(), color = Muted)
        }
        key(moduleId, step) {
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                    if (module == null) {
                        item {
                            NightCard {
                                SectionTitle("Choose a prayer or start with the basics")
                                Text("Read offline. Step-by-step instructions are still awaiting Maliki teacher review.", color = Muted)
                            }
                        }
                        items(guide.modules, key = { it.id }) { entry ->
                            StudyNavigationCard(
                                title = entry.title,
                                subtitle = entry.subtitle,
                                actionLabel = "Browse topics",
                                onOpen = { moduleId = entry.id; step = null },
                            )
                        }
                        item { ReferenceToggle(showReferences) { showReferences = !showReferences } }
                        if (showReferences) items(guide.sources, key = { it.id }) { ReferenceCard(it) }
                    } else if (topic == null) {
                        item {
                            Text("Choose a study topic. This list is not the order of prayer.", color = Muted)
                        }
                        items(module.topics, key = { it }) { id ->
                            val t = guide.topic(id)
                            StudyNavigationCard(
                                title = t.title,
                                subtitle = t.arabic,
                                actionLabel = "Open topic",
                                onOpen = { step = module.topics.indexOf(id) },
                            )
                        }
                    } else {
                        val lesson = guide.lesson(module.id, topic.id)
                        item {
                            NightCard {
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
                        item { ReferenceToggle(showReferences) { showReferences = !showReferences } }
                        if (showReferences) {
                            item { PrayerReading(module.id) }
                            items(guide.sources.filter { it.id in topic.referenceIds }, key = { it.id }) { ReferenceCard(it) }
                        }
                        item { StudyMaterial(topic.id, book, medina) }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun StudyNavigationCard(
    title: String,
    subtitle: String,
    actionLabel: String,
    onOpen: () -> Unit,
) {
    NightCard(Modifier.clickable(onClick = onOpen, role = Role.Button, onClickLabel = actionLabel)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = TextBright, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Muted, style = MaterialTheme.typography.bodyMedium)
            }
            Text("›", color = Cyan, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun ReferenceToggle(expanded: Boolean, onToggle: () -> Unit) {
    OutlinedButton(onClick = onToggle, modifier = Modifier.fillMaxWidth()) {
        Text(if (expanded) "Hide sources and reading references" else "Sources and reading references", color = Cyan)
    }
}

@Composable
private fun ReferenceCard(reference: PrayerGuideReference) {
    NightCard {
        SectionTitle(reference.title)
        Text(reference.detail, color = TextBright)
    }
}
