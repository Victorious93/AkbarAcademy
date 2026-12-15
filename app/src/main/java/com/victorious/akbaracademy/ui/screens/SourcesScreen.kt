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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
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
        "Quran text (coming later)",
        "The Hafs Quran text will come from the Tanzil Project, used unchanged under CC BY 3.0, " +
            "with full credit and a link to tanzil.net. It is not in the app yet.",
        "https://tanzil.net",
    ),
    Credit(
        "English translation (coming later)",
        "Marmaduke Pickthall's English translation is planned. Its full credit and license note will appear here " +
            "when the Quran reader is added. It is not in the app yet.",
        null,
    ),
)

@Composable
fun SourcesScreen() {
    val uri = LocalUriHandler.current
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
