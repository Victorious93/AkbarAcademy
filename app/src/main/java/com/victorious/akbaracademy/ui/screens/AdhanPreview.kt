package com.victorious.akbaracademy.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.victorious.akbaracademy.alerts.AdhanCatalog
import com.victorious.akbaracademy.alerts.AdhanTrack
import com.victorious.akbaracademy.alerts.AdhanSelection
import com.victorious.akbaracademy.data.AppSettings
import com.victorious.akbaracademy.prayer.TimeName
import com.victorious.akbaracademy.ui.theme.Cyan
import com.victorious.akbaracademy.ui.theme.Muted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun AdhanPreviewOptions(
    settings: AppSettings,
    onSelection: (TimeName, AdhanTrack?) -> Unit,
) {
    val assets = LocalContext.current.assets
    val tracks by produceState(emptyList<AdhanTrack>(), assets) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val lines = assets.open(AdhanCatalog.ASSET).bufferedReader().use { it.readLines() }
                AdhanCatalog.parse(lines).takeIf { entries ->
                    entries.all { track -> assets.open(track.assetPath).use(track::matches) }
                }.orEmpty()
            }.getOrDefault(emptyList())
        }
    }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var playing by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf(false) }

    fun stop() {
        val old = player
        player = null
        playing = null
        old?.release()
    }

    DisposableEffect(Unit) { onDispose { stop() } }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { stop() }
    if (tracks.isEmpty()) return

    SectionTitle("Preview adhan recordings")
    Text("Preview only. This does not change your alarm sound.", color = Muted)
    tracks.forEach { track ->
        Text("${track.name} · ${track.credit} · ${track.license}", color = Muted)
        OutlinedButton(onClick = {
            val shouldStart = playing != track.id
            stop()
            error = false
            if (shouldStart) {
                val next = MediaPlayer()
                player = next
                playing = track.id
                try {
                    next.setAudioAttributes(AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build())
                    assets.openFd(track.assetPath).use { fd ->
                        next.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                    }
                    next.setOnPreparedListener {
                        if (player === it) {
                            try { it.start() } catch (_: IllegalStateException) { stop(); error = true }
                        }
                    }
                    next.setOnCompletionListener { if (player === it) stop() }
                    next.setOnErrorListener { failed, _, _ ->
                        if (player === failed) { stop(); error = true }
                        true
                    }
                    next.prepareAsync()
                } catch (_: Exception) {
                    stop()
                    error = true
                }
            }
        }) { Text(if (playing == track.id) "Stop preview" else "Preview ${track.name}", color = Cyan) }
    }
    if (error) Text("Could not play this recording.", color = Cyan)

    SectionTitle("Recording preferences")
    Text("Saved for each prayer. The current build still uses your Android notification sound.", color = Muted)
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    TimeName.entries.filter { it.isPrayer }.forEach { prayer ->
        val current = AdhanSelection.find(prayer, settings.adhanSelections[prayer], tracks)
        OutlinedButton(onClick = {
            editing = if (editing == prayer.name) null else prayer.name
        }) { Text("${prayer.english}: ${current?.name ?: "Phone notification sound"}") }
        if (editing == prayer.name) {
            OutlinedButton(
                enabled = settings.adhanSelections.containsKey(prayer),
                onClick = { onSelection(prayer, null); editing = null },
            ) { Text("Use phone notification sound for ${prayer.english}") }
            tracks.filter { AdhanSelection.bind(prayer, it) != null }.forEach { track ->
                OutlinedButton(
                    enabled = track != current,
                    onClick = { onSelection(prayer, track); editing = null },
                ) { Text(if (track == current) "${track.name} (saved)" else "Save ${track.name} for ${prayer.english}") }
            }
        }
    }
}
