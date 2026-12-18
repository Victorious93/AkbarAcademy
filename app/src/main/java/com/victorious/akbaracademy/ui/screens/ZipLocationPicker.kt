package com.victorious.akbaracademy.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.victorious.akbaracademy.data.AppSettings
import com.victorious.akbaracademy.location.UsZipIndex
import com.victorious.akbaracademy.ui.MainViewModel
import com.victorious.akbaracademy.ui.theme.Cyan
import com.victorious.akbaracademy.ui.theme.Muted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun ZipLocationPicker(
    settings: AppSettings,
    vm: MainViewModel,
    locating: Boolean,
    colors: TextFieldColors,
    onSaved: () -> Unit,
) {
    var zip by rememberSaveable { mutableStateOf(settings.locationZip.orEmpty()) }
    val assets = LocalContext.current.assets
    val loaded by produceState<Result<UsZipIndex>?>(null, assets) {
        value = withContext(Dispatchers.IO) {
            runCatching { assets.open(UsZipIndex.ASSET).use(UsZipIndex::load) }
        }
    }
    val index = loaded?.getOrNull()
    val match = index?.find(zip)
    val saveError by vm.zipSaveError.collectAsStateWithLifecycle()
    if (match != null) saveError?.let { Text(it, color = Cyan) }
    OutlinedTextField(
        value = zip,
        onValueChange = {
            if (it.length <= 5 && it.all { ch -> ch in '0'..'9' }) {
                zip = it
                vm.clearZipSaveError()
            }
        },
        enabled = !locating,
        label = { Text("5-digit U.S. ZIP code") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        colors = colors,
        modifier = Modifier.fillMaxWidth(),
    )
    when {
        loaded == null -> Text("Loading offline ZIP areas…", color = Muted)
        index == null -> Text("ZIP lookup unavailable. Try phone location or manual coordinates.", color = Cyan)
        match != null -> {
            Text("ZIP ${match.zip} area found. This uses an approximate point, not your address.", color = Cyan)
            Text("Prayer times will use ${settings.zone.id}. If this ZIP is in another time zone, change it under Time zone.", color = Muted)
            OutlinedButton(
                enabled = !locating,
                onClick = { vm.setZipLocation(match, onSaved) },
            ) { Text("Use this ZIP") }
        }
        zip.length == 5 -> Text("ZIP not in the offline Census map. Try phone location or manual coordinates.", color = Cyan)
        else -> Text("No location permission or internet needed.", color = Muted)
    }
}
