package com.victorious.akbaracademy.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.victorious.akbaracademy.learn.DailyKnowledge
import com.victorious.akbaracademy.learn.MedinaContent
import com.victorious.akbaracademy.quran.QuranBook
import com.victorious.akbaracademy.ui.theme.Cyan
import com.victorious.akbaracademy.ui.theme.Muted
import java.time.LocalDate

private enum class DailyReading(val title: String) {
    QURAN("Quran of the day"),
    HADITH("Hadith of the day"),
}

@Composable
internal fun DailyKnowledgeCard(day: LocalDate, book: QuranBook?, medina: MedinaContent?) {
    var open by rememberSaveable { mutableStateOf<DailyReading?>(null) }
    NightCard {
        SectionTitle("Daily Knowledge")
        Text("Two short readings, available offline.", color = Muted)
        DailyReading.entries.forEach { reading ->
            OutlinedButton(onClick = { open = reading }, modifier = Modifier.fillMaxWidth()) {
                Text(reading.title)
            }
        }
    }
    open?.let { reading ->
        DailyReadingDialog(reading.title, onClose = { open = null }) {
            when (reading) {
                DailyReading.QURAN -> {
                    if (book == null) {
                        Text("The bundled Quran text isn’t available yet.")
                    } else {
                        val ref = DailyKnowledge.ayah(day)
                        Text("Quran reference", color = Cyan)
                        Text("${book.surah(ref.surah).transliteratedName} · ${ref.surah}:${ref.ayah}")
                        DailyArabic(book.rawArabic(ref.surah, ref.ayah))
                        Text(book.rawEnglish(ref.surah, ref.ayah))
                        Text("Arabic: Tanzil Project, Uthmani text (CC BY 3.0), tanzil.net. English: M. M. Pickthall. Full credits in Sources.", color = Muted)
                    }
                }
                DailyReading.HADITH -> {
                    val id = DailyKnowledge.hadith(day)
                    val item = medina?.sources?.get(id)?.takeUnless { it.isPending }
                    val arabic = medina?.texts?.get(id)
                    val citation = item?.citation
                    if (item == null || arabic.isNullOrBlank() || citation == null) {
                        Text("The bundled report isn’t available yet.")
                    } else {
                        Text(citation.work, color = Cyan)
                        Text(item.title)
                        Text("Arabic only. This starter collection alternates between two reports.", color = Muted)
                        DailyArabic(arabic)
                        Text(citation.author)
                        Text(citation.location)
                        Text(citation.number)
                        Text(citation.edition, color = Muted)
                        Text(citation.license, color = Muted)
                        Text(citation.revisionUrl, color = Muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyReadingDialog(title: String, onClose: () -> Unit, content: @Composable () -> Unit) {
    val height = LocalConfiguration.current.screenHeightDp.dp
    Dialog(onDismissRequest = onClose) {
        Surface(shape = MaterialTheme.shapes.large) {
            Column(Modifier.fillMaxWidth().heightIn(max = height * 0.80f).padding(16.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                OutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
                    Text("Close daily reading")
                }
                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) { content() }
            }
        }
    }
}

@Composable
private fun DailyArabic(value: String) {
    Text(
        value,
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Rtl),
        textAlign = TextAlign.Start,
    )
}
