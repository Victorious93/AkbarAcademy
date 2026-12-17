package com.victorious.akbaracademy.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.victorious.akbaracademy.learn.*
import com.victorious.akbaracademy.quran.QuranBook
import com.victorious.akbaracademy.ui.theme.*

@Composable
internal fun PrayerReading(id: String, source: PrayerGuideReference) {
    val section = PrayerStudy.chapters[id] ?: return
    val handler = LocalUriHandler.current
    var failed by rememberSaveable(id) { mutableStateOf(false) }
    NightCard {
        SectionTitle("Al-Risala · §${section.first}")
        Text(section.second, color = TextBright)
        Text("Aisha Bewley translation • opens in your browser. Find §${section.first} if the browser opens at the top.", color = Muted)
        OutlinedButton(onClick = {
            failed = runCatching { handler.openUri(source.url + "#:~:text=" + section.first) }.isFailure
        }) { Text("Read this section", color = Cyan) }
        if (failed) Text("Could not open the browser.", color = Cyan)
    }
}

@Composable
internal fun StudyMaterial(id: String, book: QuranBook?, medina: MedinaContent?) {
    val passages = PrayerStudy.passages[id].orEmpty()
    val reports = PrayerStudy.reports[id].orEmpty()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NightCard {
            SectionTitle("Ask your teacher")
            Text(PrayerStudy.questions.getValue(id), color = TextBright)
            PrayerStudy.sections[id]?.let { Text("Al-Risala • §$it (Bewley)", color = Cyan) }
        }
        if (passages.isNotEmpty()) {
            if (book == null) Text("Quran text unavailable. Check the Quran tab.", color = Cyan)
            else passages.forEach { passage -> key(passage) { StudyPassage(book, passage) } }
        }
        reports.forEach { ref ->
            val source = medina?.sources?.get(ref)
            val text = medina?.texts?.get(ref)
            if (source != null && text != null) SourceCard(source.copy(note = null), text)
            else Text("Arabic report unavailable. Check the Medina guide.", color = Cyan)
        }
    }
}

@Composable
private fun StudyPassage(book: QuranBook, p: StudyPassageRef) {
    var verse by rememberSaveable { mutableStateOf(p.first) }
    var translation by rememberSaveable { mutableStateOf(false) }
    var hidden by rememberSaveable { mutableStateOf(false) }
    NightCard {
        SectionTitle("${book.surah(p.surah).transliteratedName} • ${p.surah}:$verse")
        Text("Quran study • Tanzil, Hafs • original verse text", color = Muted)
        if (!hidden) {
            Text(book.rawArabic(p.surah, verse), Modifier.fillMaxWidth(), fontFamily = AmiriQuran,
                fontSize = 29.sp, lineHeight = 50.sp, textAlign = TextAlign.Right, color = TextBright)
            if (translation) {
                Text(book.rawEnglish(p.surah, verse), color = TextBright)
                Text("English interpretation • Pickthall", color = Muted)
            }
            TextButton(onClick = { translation = !translation }) {
                Text(if (translation) "Hide English" else "Show English", color = Cyan)
            }
        } else Text("Try reciting from memory, then check the verse.", color = Muted)
        OutlinedButton(onClick = { hidden = !hidden }) {
            Text(if (hidden) "Reveal verse" else "Hide for practice", color = Cyan)
        }
        if (p.first != p.last) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(enabled = verse > p.first, onClick = { verse--; hidden = false }) { Text("Previous verse") }
            TextButton(enabled = verse < p.last, onClick = { verse++; hidden = false }) { Text("Next verse") }
        }
    }
}
