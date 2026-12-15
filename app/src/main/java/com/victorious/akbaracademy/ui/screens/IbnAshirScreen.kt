package com.victorious.akbaracademy.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.victorious.akbaracademy.matn.IbnAshirAssets
import com.victorious.akbaracademy.matn.IbnAshirContent
import com.victorious.akbaracademy.matn.IbnAshirText
import com.victorious.akbaracademy.matn.MatnChapter
import com.victorious.akbaracademy.matn.MatnSection
import com.victorious.akbaracademy.matn.MatnVerse
import com.victorious.akbaracademy.matn.VocabEntry
import com.victorious.akbaracademy.ui.theme.Cyan
import com.victorious.akbaracademy.ui.theme.Muted
import com.victorious.akbaracademy.ui.theme.NeonGreen
import com.victorious.akbaracademy.ui.theme.Night
import com.victorious.akbaracademy.ui.theme.TextBright

private sealed interface MatnPage {
    data object Chapters : MatnPage
    data class Chapter(val id: String) : MatnPage
    data object Vocabulary : MatnPage
}

/** Card on the Learn hub that opens the Ibn Ashir chapters. */
@Composable
fun IbnAshirEntryCard(onOpen: () -> Unit) {
    NightCard {
        Text("Maliki fiqh text", color = Muted, style = MaterialTheme.typography.labelMedium)
        Text(IbnAshirText.TITLE, color = NeonGreen, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text("The Arabic text (matn) of al-Murshid al-Mu'in, with a word list.", color = TextBright, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(6.dp))
        Text(IbnAshirText.PENDING_TEXT, color = Cyan, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = onOpen,
            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Night),
        ) { Text("Open chapters") }
    }
}

/** Arabic in the bundled Amiri Quran font, laid out right to left. */
@Composable
private fun MatnArabic(text: String, size: Int, color: Color = TextBright, modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text,
            modifier = modifier.fillMaxWidth(),
            color = color,
            fontFamily = AmiriQuran,
            style = TextStyle(fontSize = size.sp, lineHeight = (size * 1.9f).sp),
        )
    }
}

/** The English explanation slot. It always shows the same fixed text until a teacher writes one. */
@Composable
private fun ExplanationSlot(text: String) {
    Spacer(Modifier.height(6.dp))
    Text("English explanation", color = Muted, style = MaterialTheme.typography.labelSmall)
    Text(text, color = Cyan, style = MaterialTheme.typography.bodyMedium)
}

@Composable
fun IbnAshirScreen(onExit: () -> Unit) {
    val context = LocalContext.current
    val loaded by produceState<Result<IbnAshirContent>?>(null) {
        value = runCatching { IbnAshirAssets.load(context) }
    }
    var pageKey by rememberSaveable { mutableStateOf("chapters") }

    BackHandler { if (pageKey == "chapters") onExit() else pageKey = "chapters" }

    val result = loaded
    when {
        result == null -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Cyan)
        }
        result.isFailure -> Column(Modifier.fillMaxSize().padding(16.dp)) {
            TextButton(onClick = onExit) { Text("‹ Back to Learn", color = Cyan) }
            Text("The Ibn Ashir file could not be read.", color = Cyan)
        }
        else -> {
            val content = result.getOrThrow()
            val page: MatnPage = when {
                pageKey == "vocab" -> MatnPage.Vocabulary
                pageKey.startsWith("chapter:") -> MatnPage.Chapter(pageKey.removePrefix("chapter:"))
                else -> MatnPage.Chapters
            }
            when (page) {
                MatnPage.Chapters -> ChaptersPage(content, onBack = onExit, onOpenChapter = { pageKey = "chapter:$it" }, onOpenVocab = { pageKey = "vocab" })
                is MatnPage.Chapter -> ChapterPage(content, page.id, onBack = { pageKey = "chapters" })
                MatnPage.Vocabulary -> VocabularyPage(content, onBack = { pageKey = "chapters" })
            }
        }
    }
}

@Composable
private fun PendingCard() {
    NightCard {
        Text(IbnAshirText.PENDING_TEXT, color = Cyan, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(
            "No Arabic text is included yet. It will be added only from a source that is cleared for reuse, and checked by a teacher.",
            color = TextBright,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun ChaptersPage(content: IbnAshirContent, onBack: () -> Unit, onOpenChapter: (String) -> Unit, onOpenVocab: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            TextButton(onClick = onBack) { Text("‹ Back to Learn", color = Cyan) }
            Text(IbnAshirText.TITLE, color = NeonGreen, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("al-Murshid al-Mu'in", color = Muted, style = MaterialTheme.typography.bodySmall)
        }
        if (content.isEmpty) item { PendingCard() }
        item {
            NightCard {
                Text(
                    "English explanations are not written yet. Each slot shows \"\${IbnAshirText.AWAITING_EXPLANATION}\" until a qualified Maliki teacher writes it.",
                    color = Cyan,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        if (content.chapters.isEmpty()) {
            item {
                NightCard {
                    Text("Chapters", color = NeonGreen, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text("No chapters are loaded yet.", color = Muted, style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            items(content.chapters) { c ->
                NightCard {
                    Text(c.title, color = NeonGreen, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = { onOpenChapter(c.id) }, border = BorderStroke(1.dp, Cyan)) { Text("Open chapter", color = Cyan) }
                }
            }
        }
        item {
            NightCard {
                Text("Word list", color = NeonGreen, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(IbnAshirText.VOCAB_STATUS, color = Cyan, style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onOpenVocab, border = BorderStroke(1.dp, Cyan)) { Text("Open word list", color = Cyan) }
            }
        }
        item {
            content.source?.let { s ->
                Text("Source: \${s.name}, \${s.edition}. \${s.license}", color = Muted, style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ChapterPage(content: IbnAshirContent, id: String, onBack: () -> Unit) {
    val chapter: MatnChapter? = content.chapters.firstOrNull { it.id == id }
    val chapterEmpty = chapter == null || (chapter.verses.isEmpty() && chapter.sections.all { it.verses.isEmpty() })
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            TextButton(onClick = onBack) { Text("‹ Back to chapters", color = Cyan) }
            Text(chapter?.title ?: "Chapter", color = NeonGreen, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        if (chapterEmpty) item { PendingCard() }
        if (chapter != null) {
            items(chapter.verses) { v -> VerseCard(content, v) }
            items(chapter.sections) { s -> SectionBlock(content, s) }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SectionBlock(content: IbnAshirContent, s: MatnSection) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        NightCard {
            MatnArabic(s.title, 24, color = NeonGreen)
            ExplanationSlot(content.explanationFor(s))
        }
        s.verses.forEach { VerseCard(content, it) }
    }
}

@Composable
private fun VerseCard(content: IbnAshirContent, v: MatnVerse) {
    NightCard {
        Row(verticalAlignment = Alignment.Top) {
            Text("\${v.number}", color = Muted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(32.dp))
            MatnArabic(v.arabic, 26, modifier = Modifier.weight(1f))
        }
        ExplanationSlot(content.explanationFor(v))
    }
}

@Composable
private fun VocabularyPage(content: IbnAshirContent, onBack: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            TextButton(onClick = onBack) { Text("‹ Back to chapters", color = Cyan) }
            Text("Word list", color = NeonGreen, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(IbnAshirText.VOCAB_STATUS, color = Cyan, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(6.dp))
            Text(IbnAshirText.VOCAB_NOTE, color = TextBright, style = MaterialTheme.typography.bodySmall)
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                Text("Arabic", color = Muted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                Text("Transliteration", color = Muted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                Text("Meaning", color = Muted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
            }
        }
        if (content.vocabulary.isEmpty()) {
            item { NightCard { Text(IbnAshirText.VOCAB_EMPTY, color = Muted, style = MaterialTheme.typography.bodyMedium) } }
        } else {
            items(content.vocabulary) { e -> VocabRow(e) }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun VocabRow(e: VocabEntry) {
    NightCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(e.arabic, color = NeonGreen, fontFamily = AmiriQuran, fontSize = 24.sp, modifier = Modifier.weight(1f))
            }
            Text(e.transliteration, color = TextBright, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(e.gloss, color = TextBright, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        }
    }
}
