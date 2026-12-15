package com.victorious.akbaracademy.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.victorious.akbaracademy.quran.QuranAssets
import com.victorious.akbaracademy.ui.theme.Cyan
import com.victorious.akbaracademy.ui.theme.NeonGreen
import com.victorious.akbaracademy.ui.theme.TextBright
import com.victorious.akbaracademy.ui.theme.Muted

private data class Credit(val title: String, val body: String, val link: String?)

private val credits = listOf(
    Credit(
        "Prayer times and Qibla: adhan-kotlin",
        "By Batoul Apps. MIT License. Used for prayer time and Qibla calculations.",
        "https://github.com/batoulapps/adhan-kotlin",
    ),
    Credit(
        "Hijri date",
        "Calculated with java.time HijrahDate (Umm al-Qura calendar tables), built into Android.",
        null,
    ),
    Credit(
        "Adhan alerts and sound",
        "Alerts use Android's own notification sound. No adhan recording is bundled with the app. " +
            "A recording will only be added if its license is clearly free, and it will be credited here.",
        null,
    ),
    Credit(
        "Time zones",
        "The list of time zones comes from the phone's own time zone database (IANA tz database, public domain). " +
            "Nothing is looked up online.",
        "https://www.iana.org/time-zones",
    ),
    Credit(
        "Android libraries",
        "Kotlin, Jetpack Compose, Material 3, AndroidX and DataStore. Apache License 2.0.",
        "https://developer.android.com/jetpack",
    ),
    Credit(
        "Quran text: Tanzil Project",
        "Hafs, Uthmani text, Tanzil version 1.1. Copyright (C) 2007-2026 Tanzil Project. Creative Commons " +
            "Attribution 3.0. Used exactly as published, never changed. Tanzil asks that a link to tanzil.net is " +
            "shown so you can keep track of changes. Full Tanzil notice below.",
        "https://tanzil.net",
    ),
    Credit(
        "Surah names and details",
        "Surah names, ayah counts and Meccan/Medinan labels come from the Tanzil quran-data.xml metadata " +
            "(CC BY, Tanzil).",
        "https://tanzil.net/docs/quran_metadata",
    ),
    Credit(
        "English translation: Pickthall",
        "The Meaning of the Glorious Koran by Marmaduke Pickthall (1930), as supplied by Tanzil (en.pickthall, " +
            "last updated Sep 4, 2010). Pickthall died in 1936, so the translation is old and out of copyright in " +
            "most countries [Likely]. Tanzil says its translations are for non-commercial use. " +
            "A translation is not the Quran itself: it is only an aid to understanding.",
        "https://tanzil.net/trans/",
    ),
    Credit(
        "Arabic lessons (Learn tab)",
        "The letters, sounds, marks and first-words lessons and their quizzes were written in-house by Victorious. " +
            "No course material was copied. They are drafts: a qualified teacher has not reviewed them yet. " +
            "There are no audio recordings. Example ayahs are read from the Tanzil text above, unchanged.",
        null,
    ),
    Credit(
        "Guide: the 'amal of Medina, and the sadl evidence page (Learn tab)",
        "English on these pages was AI-written for the app and is labelled \"Draft, teacher review pending, not a ruling\". " +
            "Books by Yasin Dutton and Umar F. Abd-Allah Wymann-Landgraf are named as further reading only, never quoted.",
        null,
    ),
    Credit(
        "Arabic source texts: Arabic Wikisource",
        "Word for word from Arabic Wikisource (by Arabic Wikisource contributors), CC BY-SA 4.0; the classical texts " +
            "themselves are public domain. Al-Layth ibn Sa'd's reply to Malik, from Ibn al-Qayyim's I'lam al-Muwaqqi'in, " +
            "part 3 (revision 107711). Two reports from Sahih al-Bukhari, numbers 794 and 724 as shown on " +
            "Wikisource (revision 253001). Wikisource does not name the printed edition. Only change: the " +
            "template for the salutation is written out as the sign it shows. Not yet cleared, so shown as " +
            "\"Source pending\": Malik's letter to al-Layth, al-Mudawwana, Ibn Abi Shayba's Musannaf. No English " +
            "translation of these texts is bundled.",
        "https://creativecommons.org/licenses/by-sa/4.0/",
    ),
    Credit(
        "Arabic font: Amiri Quran",
        "Copyright 2010-2022 The Amiri Project Authors. SIL Open Font License 1.1. Used unchanged.",
        "https://github.com/aliftype/amiri",
    ),
)

@Composable
fun SourcesScreen() {
    val uri = LocalUriHandler.current
    val context = LocalContext.current
    var notice by remember { mutableStateOf(emptyList<String>()) }
    LaunchedEffect(Unit) { notice = runCatching { QuranAssets.tanzilNotice(context) }.getOrDefault(emptyList()) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Sources", color = NeonGreen, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "Every text and tool in Akbar Academy is credited here. No accounts, no ads, no tracking.",
            color = Muted,
            style = MaterialTheme.typography.bodyMedium,
        )
        credits.forEach { c ->
            NightCard {
                SectionTitle(c.title)
                Text(c.body, color = TextBright, style = MaterialTheme.typography.bodyMedium)
                c.link?.let { link ->
                    Spacer(Modifier.height(6.dp))
                    Text(
                        link,
                        color = Cyan,
                        textDecoration = TextDecoration.Underline,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.clickable { runCatching { uri.openUri(link) } },
                    )
                }
            }
        }
        if (notice.isNotEmpty()) {
            NightCard {
                SectionTitle("Tanzil Quran text notice")
                Text(notice.joinToString("\n"), color = Muted, style = MaterialTheme.typography.bodySmall)
            }
        }
        NightCard {
            SectionTitle("About this build")
            Text(
                "Private test build (v0.1, in progress). App code by Victorious, Apache License 2.0.",
                color = TextBright,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
