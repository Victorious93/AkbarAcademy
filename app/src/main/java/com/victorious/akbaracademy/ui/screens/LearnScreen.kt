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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.victorious.akbaracademy.learn.Letter
import com.victorious.akbaracademy.learn.LessonItem
import com.victorious.akbaracademy.learn.LessonSection
import com.victorious.akbaracademy.learn.LearnContent
import com.victorious.akbaracademy.learn.UnitHeader
import com.victorious.akbaracademy.learn.UnitProgress
import com.victorious.akbaracademy.learn.Word
import com.victorious.akbaracademy.quran.QuranBook
import com.victorious.akbaracademy.ui.LearnPage
import com.victorious.akbaracademy.ui.LearnViewModel
import com.victorious.akbaracademy.ui.QuizState
import com.victorious.akbaracademy.ui.theme.Cyan
import com.victorious.akbaracademy.ui.theme.Muted
import com.victorious.akbaracademy.ui.theme.NeonGreen
import com.victorious.akbaracademy.ui.theme.Night
import com.victorious.akbaracademy.ui.theme.NightLine
import com.victorious.akbaracademy.ui.theme.TextBright
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue

private fun String.hasArabic() = any { it in '\u0600'..'\u06FF' }

/** Arabic text in the Amiri Quran font (OFL), with enough line height for the marks. */
@Composable
private fun ArText(text: String, size: Int, modifier: Modifier = Modifier, color: Color = TextBright, align: TextAlign? = null) {
    Text(
        text,
        modifier = modifier,
        color = color,
        fontFamily = AmiriQuran,
        fontSize = size.sp,
        lineHeight = (size * 1.8f).sp,
        textAlign = align,
    )
}

@Composable
fun LearnScreen(vm: LearnViewModel, quranBook: QuranBook?) {
    val content by vm.content.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val page by vm.page.collectAsStateWithLifecycle()
    val quiz by vm.quiz.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val medina by vm.medina.collectAsStateWithLifecycle()
    val medinaError by vm.medinaError.collectAsStateWithLifecycle()

    BackHandler(enabled = page != LearnPage.Hub) { vm.back() }

    var showIbnAshir by rememberSaveable { mutableStateOf(false) }
    var showPrayerGuide by rememberSaveable { mutableStateOf(false) }
    var showSurahPractice by rememberSaveable { mutableStateOf(false) }
    if (showSurahPractice) {
        SurahPracticeScreen(quranBook, onExit = { showSurahPractice = false })
        return
    }
    if (showPrayerGuide) {
        PrayerGuideScreen(quranBook, medina, onExit = { showPrayerGuide = false })
        return
    }
    if (showIbnAshir) {
        IbnAshirScreen(onExit = { showIbnAshir = false })
        return
    }

    val c = content
    when {
        error != null -> Text(error!!, color = Cyan, modifier = Modifier.padding(16.dp))
        c == null -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Cyan)
        }
        else -> when (val p = page) {
            LearnPage.Hub -> Hub(c, progress, vm, medina != null, medinaError, onOpenIbnAshir = { showIbnAshir = true }, onOpenPrayerGuide = { showPrayerGuide = true }, onOpenSurahPractice = { showSurahPractice = true })
            LearnPage.MedinaGuide -> medina?.let { MedinaGuideView(it, vm) } ?: vm.openHub()
            is LearnPage.MedinaTopic -> medina?.let { MedinaTopicView(it, p.id, vm) } ?: vm.openHub()
            LearnPage.Sadl -> medina?.let { SadlView(it, vm) } ?: vm.openHub()
            is LearnPage.Lesson -> Lesson(c, p.unit, quranBook, vm)
            is LearnPage.Quiz -> {
                val q = quiz
                if (q != null) QuizView(q, vm) else vm.openHub()
            }
        }
    }
}

@Composable
private fun Hub(content: LearnContent, progress: Map<Int, UnitProgress>, vm: LearnViewModel, medinaReady: Boolean, medinaError: String?, onOpenIbnAshir: () -> Unit, onOpenPrayerGuide: () -> Unit, onOpenSurahPractice: () -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            Text("Learn", color = NeonGreen, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(
                "Quranic Arabic, daily worship and the Maliki school. Bundled lessons work offline.",
                color = Muted,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(8.dp))
            NightCard {
                Text(
                    "Draft: a qualified teacher has not reviewed these lessons yet. Please check anything important with a teacher.",
                    color = Cyan,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        item { PrayerGuideEntryCard(onOpen = onOpenPrayerGuide) }
        item { OutlinedButton(onClick = onOpenSurahPractice, modifier = Modifier.fillMaxWidth()) { Text("Practice surahs") } }
        items(content.headers) { h -> UnitCard(h, progress[h.id] ?: UnitProgress(), vm) }
        item {
            MedinaHubCard(vm, medinaReady)
            medinaError?.let { Text(it, color = Cyan, style = MaterialTheme.typography.bodySmall) }
        }
        item { IbnAshirEntryCard(onOpen = onOpenIbnAshir) }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun UnitCard(h: UnitHeader, p: UnitProgress, vm: LearnViewModel) {
    NightCard {
        Text("Unit ${h.id}", color = Muted, style = MaterialTheme.typography.labelMedium)
        Text(h.title, color = NeonGreen, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(h.summary, color = TextBright, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(6.dp))
        Text(h.status, color = Cyan, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(6.dp))
        val lesson = if (p.lessonViewed) "Lesson read" else "Lesson not opened yet"
        val quiz = if (p.quizTaken) "Quiz best ${p.bestPercent}% (last ${p.lastPercent}%, ${p.attempts} tries)" else "Quiz not taken yet"
        Text("$lesson  ·  $quiz", color = Muted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { vm.openLesson(h.id) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Night),
            ) { Text("Open lesson") }
            OutlinedButton(onClick = { vm.startQuiz(h.id) }, border = BorderStroke(1.dp, Cyan)) {
                Text("Take quiz", color = Cyan)
            }
        }
    }
}

@Composable
private fun Lesson(content: LearnContent, unit: Int, quranBook: QuranBook?, vm: LearnViewModel) {
    val header = content.headers.first { it.id == unit }
    val intro = when (unit) {
        1 -> content.letters.intro
        2 -> content.sounds.intro
        3 -> content.marks.intro
        else -> content.words.intro
    }
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            TextButton(onClick = { vm.openHub() }) { Text("‹ Back to Learn", color = Cyan) }
            Text("Unit ${header.id}: ${header.title}", color = NeonGreen, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(header.status, color = Cyan, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(6.dp))
            NightCard { intro.forEach { Text(it, color = TextBright, style = MaterialTheme.typography.bodyMedium); Spacer(Modifier.height(6.dp)) } }
        }
        when (unit) {
            1 -> items(content.letters.letters) { LetterCard(it) }
            2 -> items(content.sounds.sections) { SectionCard(it) }
            3 -> items(content.marks.sections) { SectionCard(it) }
            else -> items(content.words.words) { WordCard(it, quranBook) }
        }
        item {
            Button(
                onClick = { vm.startQuiz(unit) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Night),
            ) { Text("Take the quiz for this unit") }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LetterCard(l: Letter) {
    NightCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ArText(l.char, 48, color = NeonGreen, modifier = Modifier.padding(end = 16.dp))
            Column(Modifier.weight(1f)) {
                Text("${l.order}. ${l.transliteration}", color = TextBright, style = MaterialTheme.typography.titleMedium)
                ArText(l.name, 22, color = Muted)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(l.sound, color = TextBright, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            FormCell("Alone", l.forms.isolated)
            FormCell("Start", l.forms.initial)
            FormCell("Middle", l.forms.medial)
            FormCell("End", l.forms.ending)
        }
        if (!l.joinsForward) {
            Spacer(Modifier.height(6.dp))
            Text("Does not join to the letter after it.", color = Cyan, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun FormCell(label: String, text: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ArText(text, 34, color = NeonGreen, align = TextAlign.Center)
        Text(label, color = Muted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun SectionCard(s: LessonSection) {
    NightCard {
        SectionTitle(s.heading)
        s.body.forEach { Text(it, color = TextBright, style = MaterialTheme.typography.bodyMedium); Spacer(Modifier.height(6.dp)) }
        s.items.forEach { ItemRow(it) }
    }
}

@Composable
private fun ItemRow(i: LessonItem) {
    Spacer(Modifier.height(6.dp))
    Text(i.title, color = NeonGreen, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    i.arabic?.let { ArText(it, 30, color = Cyan) }
    Text(i.text, color = TextBright, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun WordCard(w: Word, book: QuranBook?) {
    NightCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ArText(w.arabic, 40, color = NeonGreen, modifier = Modifier.padding(end = 16.dp))
            Column(Modifier.weight(1f)) {
                Text(w.transliteration, color = TextBright, style = MaterialTheme.typography.titleMedium)
                Text(w.partOfSpeech, color = Muted, style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text("Meaning: ${w.meaning}", color = TextBright, style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (w.root != null) "Root: " else "Root: none to show", color = TextBright, style = MaterialTheme.typography.bodyMedium)
            w.root?.let { ArText(it, 22, color = Cyan) }
        }
        w.note?.let { Text(it, color = Muted, style = MaterialTheme.typography.bodySmall) }
        Spacer(Modifier.height(6.dp))
        Text("Example: Quran ${w.ayah}", color = Cyan, style = MaterialTheme.typography.labelMedium)
        val ayahText = remember(book, w.ayah) { book?.let { runCatching { it.rawArabic(w.surahNumber, w.ayahNumber) }.getOrNull() } }
        if (ayahText != null) {
            ArText(ayahText, 24, color = TextBright, modifier = Modifier.fillMaxWidth(), align = TextAlign.Center)
            Text("Tanzil text, shown unchanged.", color = Muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun QuizView(q: QuizState, vm: LearnViewModel) {
    if (q.finished) {
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Quiz finished", color = NeonGreen, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Score: ${q.correctCount} of ${q.questions.size}  (${q.percent}%)", color = TextBright, style = MaterialTheme.typography.titleLarge)
            Text("Your score is saved on this phone.", color = Muted, style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = { vm.startQuiz(q.unit) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Night),
            ) { Text("Try again") }
            OutlinedButton(onClick = { vm.openLesson(q.unit) }, border = BorderStroke(1.dp, Cyan)) { Text("Back to the lesson", color = Cyan) }
            TextButton(onClick = { vm.openHub() }) { Text("Back to Learn", color = Cyan) }
        }
        return
    }
    val question = q.current ?: return
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Text("Unit ${q.unit} quiz  ·  Question ${q.index + 1} of ${q.questions.size}", color = Muted, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            NightCard {
                Text(question.prompt, color = TextBright, style = MaterialTheme.typography.titleMedium)
                question.promptArabic?.let {
                    ArText(it, 56, color = NeonGreen, modifier = Modifier.fillMaxWidth(), align = TextAlign.Center)
                }
            }
        }
        items(question.options) { o ->
            val answered = q.picked != null
            val isPicked = q.picked == o.text
            val border = when {
                answered && o.correct -> NeonGreen
                answered && isPicked -> Cyan
                else -> NightLine
            }
            OutlinedButton(
                onClick = { vm.pick(o.text) },
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(if (answered && (o.correct || isPicked)) 3.dp else 1.dp, border),
            ) {
                val mark = if (answered && o.correct) "✓  " else if (answered && isPicked) "✗  " else ""
                if (o.text.hasArabic()) {
                    ArText(mark + o.text, 28, color = TextBright, align = TextAlign.Center)
                } else {
                    Text(mark + o.text, color = TextBright, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                }
            }
        }
        item {
            if (q.picked != null) {
                val right = q.picked == question.correctText
                Text(
                    if (right) "Correct." else "Not quite. The right answer is marked with a tick.",
                    color = if (right) NeonGreen else Cyan,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = { vm.next() },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Night),
                ) { Text(if (q.index + 1 >= q.questions.size) "See my score" else "Next") }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
