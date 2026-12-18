package com.victorious.akbaracademy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.victorious.akbaracademy.learn.MedinaContent
import com.victorious.akbaracademy.learn.MedinaText
import com.victorious.akbaracademy.learn.SourceItem
import com.victorious.akbaracademy.ui.LearnViewModel
import com.victorious.akbaracademy.ui.theme.Cyan
import com.victorious.akbaracademy.ui.theme.Muted
import com.victorious.akbaracademy.ui.theme.NeonGreen
import com.victorious.akbaracademy.ui.theme.Night
import com.victorious.akbaracademy.ui.theme.TextBright

/** The label every English page here carries. */
@Composable
private fun DraftLabel() {
    Text(
        MedinaText.LABEL,
        color = Cyan,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .border(BorderStroke(1.dp, Cyan), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

/** A block of Arabic, right to left, in the bundled Amiri Quran font. */
@Composable
private fun ArabicBlock(text: String) {
    text.split("\n\n").forEach { para ->
        Text(
            para.trim(),
            modifier = Modifier.fillMaxWidth(),
            color = TextBright,
            fontFamily = AmiriQuran,
            fontSize = 21.sp,
            lineHeight = 38.sp,
            textAlign = TextAlign.Right,
            style = TextStyle(textDirection = TextDirection.Rtl),
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun BackRow(text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) { Text("‹ $text", color = Cyan) }
}

/** Card on the Learn hub that opens the guide. */
@Composable
fun MedinaHubCard(vm: LearnViewModel, ready: Boolean) {
    NightCard {
        Text("Guide", color = Muted, style = MaterialTheme.typography.labelMedium)
        Text("The 'amal of Medina", color = NeonGreen, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(
            "What the practice of the people of Medina is, why Imam Malik relied on it, and the people behind it. " +
                "Includes the sadl evidence page.",
            color = TextBright,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(6.dp))
        DraftLabel()
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { vm.openMedinaGuide() },
            enabled = ready,
            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Night),
        ) { Text("Open guide") }
    }
}

@Composable
fun MedinaGuideView(m: MedinaContent, vm: LearnViewModel) {
    val g = m.guide
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            BackRow("Back to Learn") { vm.openHub() }
            Text(g.title, color = NeonGreen, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            DraftLabel()
            Spacer(Modifier.height(6.dp))
            Text(g.summary, color = TextBright, style = MaterialTheme.typography.bodyMedium)
        }
        items(g.pages) { p ->
            NightCard(Modifier.clickable { vm.openMedinaTopic(p.id) }) {
                Text(p.title, color = NeonGreen, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Open ›", color = Cyan, style = MaterialTheme.typography.labelMedium)
            }
        }
        item {
            NightCard {
                Text("Evidence page", color = Muted, style = MaterialTheme.typography.labelMedium)
                Text(m.sadl.title, color = NeonGreen, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { vm.openSadl() }, border = BorderStroke(1.dp, Cyan)) { Text("Open evidence page", color = Cyan) }
            }
        }
        item {
            NightCard {
                SectionTitle("Further reading")
                Text(g.furtherReadingNote, color = Muted, style = MaterialTheme.typography.bodySmall)
                g.furtherReading.forEach { r ->
                    Spacer(Modifier.height(6.dp))
                    Text("${r.author}, ${r.title} (${r.details})", color = TextBright, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun MedinaTopicView(m: MedinaContent, id: String, vm: LearnViewModel) {
    val p = m.guide.pages.firstOrNull { it.id == id } ?: return MedinaGuideView(m, vm)
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            BackRow("Back to the guide") { vm.openMedinaGuide() }
            Text(p.title, color = NeonGreen, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            DraftLabel()
            Spacer(Modifier.height(6.dp))
            NightCard {
                p.paragraphs.forEach { Text(it, color = TextBright, style = MaterialTheme.typography.bodyMedium); Spacer(Modifier.height(8.dp)) }
            }
        }
        items(p.sourceIds) { SourceCard(m.source(it), m.texts[it]) }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun SadlView(m: MedinaContent, vm: LearnViewModel) {
    val s = m.sadl
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            BackRow("Back to the guide") { vm.openMedinaGuide() }
            Text(s.title, color = NeonGreen, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            DraftLabel()
            Spacer(Modifier.height(6.dp))
            NightCard {
                s.intro.forEach { Text(it, color = TextBright, style = MaterialTheme.typography.bodyMedium); Spacer(Modifier.height(8.dp)) }
                Text(s.otherViews, color = Cyan, style = MaterialTheme.typography.bodyMedium)
            }
        }
        items(s.evidenceIds) { SourceCard(m.source(it), m.texts[it]) }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
internal fun SourceCard(item: SourceItem, text: String?, linkToSource: Boolean = true) {
    val uri = LocalUriHandler.current
    NightCard {
        Text(item.slotLabel, color = if (item.isPending) Cyan else Muted, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Text(item.title, color = NeonGreen, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        if (item.isPending || text == null) {
            Text(item.pendingReason ?: "This source has not been cleared yet.", color = Muted, style = MaterialTheme.typography.bodyMedium)
            return@NightCard
        }
        item.note?.let {
            Text(it, color = TextBright, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            Text(MedinaText.LABEL, color = Cyan, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(8.dp))
        }
        ArabicBlock(text)
        item.translation?.let { Text(it, color = Muted, style = MaterialTheme.typography.bodySmall); Spacer(Modifier.height(6.dp)) }
        item.citation?.let { c ->
            SectionTitle("Source")
            Text("${c.work}, ${c.author}", color = TextBright, style = MaterialTheme.typography.bodyMedium)
            Text(c.location, color = TextBright, style = MaterialTheme.typography.bodySmall)
            Text("Number: ${c.number}", color = TextBright, style = MaterialTheme.typography.bodySmall)
            Text("Edition used: ${c.edition}", color = Muted, style = MaterialTheme.typography.bodySmall)
            Text("License: ${c.license}", color = Muted, style = MaterialTheme.typography.bodySmall)
            if (linkToSource) Text(
                c.revisionUrl,
                color = Cyan,
                textDecoration = TextDecoration.Underline,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.clickable { runCatching { uri.openUri(c.revisionUrl) } },
            )
        }
    }
}
