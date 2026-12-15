package com.victorious.akbaracademy.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.victorious.akbaracademy.R
import com.victorious.akbaracademy.quran.AyahView
import com.victorious.akbaracademy.quran.QuranBook
import com.victorious.akbaracademy.quran.QuranPrefs
import com.victorious.akbaracademy.quran.RevelationType
import com.victorious.akbaracademy.quran.Surah
import com.victorious.akbaracademy.ui.QuranViewModel
import com.victorious.akbaracademy.ui.theme.Cyan
import com.victorious.akbaracademy.ui.theme.ErrorRed
import com.victorious.akbaracademy.ui.theme.Muted
import com.victorious.akbaracademy.ui.theme.NeonGreen
import com.victorious.akbaracademy.ui.theme.Night
import com.victorious.akbaracademy.ui.theme.NightLine
import com.victorious.akbaracademy.ui.theme.NightRaised
import com.victorious.akbaracademy.ui.theme.TextBright
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

/** Amiri Quran (SIL Open Font License 1.1). */
val AmiriQuran = FontFamily(Font(R.font.amiri_quran))

const val TANZIL_URL = "https://tanzil.net"
const val TANZIL_CREDIT = "Quran text: Tanzil Project (tanzil.net), CC BY 3.0, unchanged. English: Pickthall (1930)."

@Composable
fun QuranScreen(vm: QuranViewModel) {
    val book by vm.book.collectAsStateWithLifecycle()
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    // 0 = surah list. Otherwise the surah being read.
    var openSurah by rememberSaveable { mutableIntStateOf(0) }
    var openAyah by rememberSaveable { mutableIntStateOf(1) }

    BackHandler(enabled = openSurah != 0) { openSurah = 0 }

    val b = book
    val p = prefs
    when {
        error != null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(error ?: "", color = ErrorRed)
        }
        b == null || p == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Cyan)
        }
        openSurah == 0 -> SurahList(
            book = b,
            prefs = p,
            onOpen = { s, a -> openAyah = a; openSurah = s },
        )
        else -> SurahReader(
            book = b,
            surah = b.surah(openSurah),
            startAyah = openAyah,
            prefs = p,
            vm = vm,
            onBack = { openSurah = 0 },
        )
    }
}

@Composable
private fun TanzilCredit(modifier: Modifier = Modifier) {
    val uri = LocalUriHandler.current
    Column(modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(TANZIL_CREDIT, color = Muted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        Text(
            "tanzil.net",
            color = Cyan,
            textDecoration = TextDecoration.Underline,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.clickable { runCatching { uri.openUri(TANZIL_URL) } }.padding(8.dp),
        )
    }
}

@Composable
private fun SurahList(book: QuranBook, prefs: QuranPrefs, onOpen: (surah: Int, ayah: Int) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text("Quran", color = NeonGreen, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(
                "Hafs, Uthmani script, with Pickthall's English. Works offline.",
                color = Muted,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (prefs.lastSurah in 1..114) {
            item {
                val s = book.surah(prefs.lastSurah)
                val ayah = prefs.lastAyah.coerceIn(1, s.ayahCount)
                NightCard(Modifier.clickable { onOpen(s.number, ayah) }) {
                    SectionTitle("Continue reading")
                    Text(
                        "${s.number}. ${s.transliteratedName} (${s.englishName}), ayah $ayah",
                        color = TextBright,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
        items(book.surahs, key = { it.number }) { s -> SurahRow(s) { onOpen(s.number, 1) } }
        item { TanzilCredit() }
    }
}

@Composable
private fun SurahRow(s: Surah, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NightRaised)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NumberBadge(s.number)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(s.transliteratedName, color = TextBright, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
            val place = when (s.type) {
                RevelationType.MECCAN -> "Meccan"
                RevelationType.MEDINAN -> "Medinan"
                null -> null
            }
            Text(
                listOfNotNull(s.englishName, place, "${s.ayahCount} ayahs").joinToString(" · "),
                color = Muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(s.arabicName, color = NeonGreen, fontFamily = AmiriQuran, fontSize = 24.sp)
        }
    }
}

@Composable
private fun NumberBadge(n: Int) {
    Box(
        Modifier.size(38.dp).clip(CircleShape).background(Night).border(1.dp, NightLine, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(n.toString(), color = Cyan, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SurahReader(
    book: QuranBook,
    surah: Surah,
    startAyah: Int,
    prefs: QuranPrefs,
    vm: QuranViewModel,
    onBack: () -> Unit,
) {
    val ayahs = remember(surah.number) { book.ayahs(surah.number) }
    // List index 0 is the surah banner, so ayah N is at index N.
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = startAyah.coerceIn(1, surah.ayahCount) - 1)
    var opened by rememberSaveable(surah.number) { mutableStateOf(listOf<Int>()) }
    var showControls by rememberSaveable { mutableStateOf(false) }
    // The size slider is smooth on screen and saved when you let go.
    var sliderSize by remember(prefs.arabicSizeSp) { mutableStateOf(prefs.arabicSizeSp) }

    LaunchedEffect(surah.number) {
        snapshotFlow { listState.firstVisibleItemIndex }.collectLatest { index ->
            delay(500)
            vm.saveLastRead(surah.number, index.coerceIn(1, surah.ayahCount))
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ Surahs", color = Cyan) }
            Text(
                "${surah.number}. ${surah.transliteratedName}",
                color = TextBright,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            TextButton(onClick = { showControls = !showControls }) { Text("Aa", color = NeonGreen, fontWeight = FontWeight.Bold) }
        }
        if (showControls) {
            Column(Modifier.fillMaxWidth().background(NightRaised).padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("Arabic text size", color = Muted, style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = sliderSize,
                    onValueChange = { sliderSize = it },
                    onValueChangeFinished = { vm.setArabicSize(sliderSize) },
                    valueRange = QuranPrefs.MIN_SIZE..QuranPrefs.MAX_SIZE,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonGreen,
                        activeTrackColor = NeonGreen,
                        inactiveTrackColor = NightLine,
                    ),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Show Pickthall English under every ayah", color = TextBright, modifier = Modifier.weight(1f))
                    Switch(
                        checked = prefs.showAllTranslations,
                        onCheckedChange = { vm.setShowAll(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Night,
                            checkedTrackColor = NeonGreen,
                            uncheckedThumbColor = Muted,
                            uncheckedTrackColor = NightLine,
                        ),
                    )
                }
            }
        }
        HorizontalDivider(color = NightLine)
        LazyColumn(Modifier.fillMaxSize(), state = listState, contentPadding = PaddingValues(16.dp)) {
            item(key = "banner") { SurahBanner(book, surah, sliderSize, prefs.showAllTranslations) }
            items(ayahs, key = { it.number }) { a ->
                val showEnglish = prefs.showAllTranslations || a.number in opened
                AyahItem(
                    ayah = a,
                    sizeSp = sliderSize,
                    showEnglish = showEnglish,
                    canToggle = !prefs.showAllTranslations,
                    onToggle = { opened = if (a.number in opened) opened - a.number else opened + a.number },
                )
            }
            item(key = "credit") { TanzilCredit() }
        }
    }
}

@Composable
private fun SurahBanner(book: QuranBook, surah: Surah, sizeSp: Float, showEnglish: Boolean) {
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(surah.arabicName, color = NeonGreen, fontFamily = AmiriQuran, fontSize = (sizeSp * 1.3f).sp)
        }
        Text(
            "${surah.englishName} · ${surah.ayahCount} ayahs" + when (surah.type) {
                RevelationType.MECCAN -> " · Meccan"
                RevelationType.MEDINAN -> " · Medinan"
                null -> ""
            },
            color = Muted,
            style = MaterialTheme.typography.bodySmall,
        )
        // Bismillah: shown here for every surah except al-Fatiha (where it is ayah 1) and at-Tawbah (none).
        if (surah.hasSeparateBismillah) {
            Spacer(Modifier.height(12.dp))
            ArabicText(book.bismillah, sizeSp, Modifier.fillMaxWidth(), TextAlign.Center)
            if (showEnglish) EnglishText(book.bismillahEnglish, sizeSp)
        }
        HorizontalDivider(color = NightLine, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun ArabicText(text: String, sizeSp: Float, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text,
            modifier = modifier,
            color = TextBright,
            fontFamily = AmiriQuran,
            style = TextStyle(fontSize = sizeSp.sp, lineHeight = (sizeSp * 1.9f).sp, textAlign = align),
        )
    }
}

@Composable
private fun EnglishText(text: String, arabicSizeSp: Float) {
    val size = (arabicSizeSp * 0.55f).coerceAtLeast(14f)
    Text(
        text,
        color = Cyan,
        fontSize = size.sp,
        lineHeight = (size * 1.45f).sp,
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
    )
}

@Composable
private fun AyahItem(ayah: AyahView, sizeSp: Float, showEnglish: Boolean, canToggle: Boolean, onToggle: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${ayah.surah}:${ayah.number}",
                color = NeonGreen,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(NightRaised).padding(horizontal = 8.dp, vertical = 2.dp),
            )
            Spacer(Modifier.weight(1f))
            if (canToggle) {
                TextButton(onClick = onToggle) {
                    Text(if (showEnglish) "Hide Pickthall" else "Pickthall", color = Cyan)
                }
            }
        }
        ArabicText(ayah.arabic, sizeSp, Modifier.fillMaxWidth())
        if (showEnglish) EnglishText(ayah.english, sizeSp)
        HorizontalDivider(color = NightLine, modifier = Modifier.padding(top = 10.dp))
    }
}
