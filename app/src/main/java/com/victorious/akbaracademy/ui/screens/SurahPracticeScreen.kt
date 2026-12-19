package com.victorious.akbaracademy.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.victorious.akbaracademy.quran.QuranBook
import com.victorious.akbaracademy.ui.theme.Cyan
import com.victorious.akbaracademy.ui.theme.Muted

@Composable
internal fun SurahPracticeScreen(book: QuranBook?, onExit: () -> Unit) {
    var chapterOpen by rememberSaveable { mutableStateOf(false) }
    var verse by rememberSaveable { mutableIntStateOf(1) }
    var showEnglish by rememberSaveable { mutableStateOf(false) }
    fun back() {
        if (chapterOpen) chapterOpen = false else onExit()
    }
    BackHandler { back() }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = ::back) {
            Text(if (chapterOpen) "‹ Surah practice" else "‹ Back to Learn")
        }
        Text(if (chapterOpen) "Al-Fatihah" else "Practice surahs", style = MaterialTheme.typography.headlineSmall, color = Cyan)
        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (book == null) {
                Text("The bundled Quran text isn’t available yet.", color = Muted)
            } else if (!chapterOpen) {
                Text("Read one ayah at a time. Recitation audio is not included in this preview.", color = Muted)
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { verse = 1; chapterOpen = true },
                ) { Text("Al-Fatihah") }
            } else {
                val count = book.surah(1).ayahCount
                val current = verse.coerceIn(1, count)
                Text("Ayah $current of $count", color = Cyan, style = MaterialTheme.typography.titleMedium)
                NightCard {
                    Text(
                        book.rawArabic(1, current),
                        modifier = Modifier.fillMaxWidth(),
                        fontFamily = AmiriQuran,
                        fontSize = 32.sp,
                        lineHeight = 56.sp,
                        textAlign = TextAlign.Start,
                        style = MaterialTheme.typography.headlineMedium.copy(textDirection = TextDirection.Rtl),
                    )
                    TextButton(onClick = { showEnglish = !showEnglish }) {
                        Text(if (showEnglish) "Hide English" else "Show English")
                    }
                    if (showEnglish) Text(book.rawEnglish(1, current))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { verse = current - 1 },
                        enabled = current > 1,
                        modifier = Modifier.weight(1f),
                    ) { Text("Previous ayah") }
                    OutlinedButton(
                        onClick = { verse = current + 1 },
                        enabled = current < count,
                        modifier = Modifier.weight(1f),
                    ) { Text("Next ayah") }
                }
                Text("Arabic: Tanzil Project. English: M. M. Pickthall. Full credits in Sources.", color = Muted)
            }
        }
    }
}
