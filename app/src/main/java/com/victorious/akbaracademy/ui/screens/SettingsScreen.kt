package com.victorious.akbaracademy.ui.screens

import androidx.compose.material3.TextButton
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.victorious.akbaracademy.alerts.AlertChannel
import com.victorious.akbaracademy.prayer.TimeName
import com.victorious.akbaracademy.prayer.TimeZoneOptions
import com.victorious.akbaracademy.data.AppSettings
import com.victorious.akbaracademy.data.LocationSource
import com.victorious.akbaracademy.hijri.HijriCalendar
import com.victorious.akbaracademy.location.DeviceLocation
import com.victorious.akbaracademy.prayer.AsrSchool
import com.victorious.akbaracademy.prayer.angleSummary
import com.victorious.akbaracademy.prayer.displayName
import com.victorious.akbaracademy.prayer.selectableMethods
import com.victorious.akbaracademy.ui.MainViewModel
import com.victorious.akbaracademy.ui.theme.Cyan
import com.victorious.akbaracademy.ui.theme.NeonGreen
import com.victorious.akbaracademy.ui.theme.TextBright
import com.victorious.akbaracademy.ui.theme.Muted
import com.victorious.akbaracademy.ui.theme.Night
import com.victorious.akbaracademy.ui.theme.NightLine
import java.util.Locale

@Composable
fun SettingsScreen(settings: AppSettings, vm: MainViewModel, locating: Boolean) {
    val context = LocalContext.current
    var latText by rememberSaveable { mutableStateOf("") }
    var lonText by rememberSaveable { mutableStateOf("") }
    var showZip by rememberSaveable { mutableStateOf(false) }
    var showCoordinates by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(settings.latitude, settings.longitude) {
        settings.latitude?.let { latText = "%.5f".format(Locale.US, it) }
        settings.longitude?.let { lonText = "%.5f".format(Locale.US, it) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        if (result.values.any { it }) vm.useDeviceLocation()
        else error = "Location permission was not given. You can still enter your location by hand."
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NeonGreen,
        unfocusedBorderColor = NightLine,
        focusedLabelColor = NeonGreen,
        unfocusedLabelColor = Muted,
        cursorColor = NeonGreen,
        focusedTextColor = TextBright,
        unfocusedTextColor = TextBright,
        focusedContainerColor = Night,
        unfocusedContainerColor = Night,
    )
    val radioColors = RadioButtonDefaults.colors(selectedColor = NeonGreen, unselectedColor = Muted)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Settings", color = NeonGreen, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        NightCard {
            SectionTitle("Prayer location")
            val sourceText = when (settings.locationSource) {
                LocationSource.DEVICE -> "From this phone's location"
                LocationSource.MANUAL -> "Entered by hand"
                LocationSource.US_ZIP -> settings.locationZip?.let { "U.S. ZIP $it" } ?: "U.S. ZIP area"
                null -> "Not set yet"
            }
            Text(sourceText, color = Muted, style = MaterialTheme.typography.bodySmall)
            Text("Time zone: ${settings.zone.id}", color = TextBright)
            Text("Use this phone's location where you pray. If you’re traveling, refresh after you arrive.", color = Muted)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    error = null
                    if (DeviceLocation.hasPermission(context)) vm.useDeviceLocation()
                    else permissionLauncher.launch(
                        arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION),
                    )
                },
                enabled = !locating,
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Night),
            ) { Text(if (locating) "Finding you..." else if (settings.hasLocation) "Refresh phone location" else "Use my current location") }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = { showZip = !showZip }, enabled = !locating) {
                Text(if (showZip) "Hide U.S. ZIP search" else "Enter U.S. ZIP code", color = NeonGreen)
            }
            if (showZip) ZipLocationPicker(settings, vm, locating, fieldColors) { showZip = false }
            TextButton(onClick = { showCoordinates = !showCoordinates }, enabled = !locating) {
                Text(if (showCoordinates) "Hide manual coordinates" else "Enter coordinates manually", color = Cyan)
            }
            if (showCoordinates) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = latText,
                        onValueChange = { latText = it },
                        label = { Text("Latitude") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = lonText,
                        onValueChange = { lonText = it },
                        label = { Text("Longitude") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { error = vm.setManualLocation(latText, lonText) }, enabled = !locating) {
                    Text("Save location", color = NeonGreen)
                }
            }
            error?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Your location is kept only on this phone. The app has no internet access.",
                color = Muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        NightCard {
            SectionTitle("Calculation method")
            Text("Default: Muslim World League (Fajr 18°, Isha 17°).", color = Muted, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(6.dp))
            selectableMethods.forEach { m ->
                ChoiceRow(
                    selected = settings.method == m,
                    title = m.displayName(),
                    subtitle = m.angleSummary(),
                    onClick = { vm.setMethod(m) },
                    radioColors = radioColors,
                )
            }
        }

        NightCard {
            SectionTitle("Asr time")
            AsrSchool.entries.forEach { s ->
                ChoiceRow(
                    selected = settings.school == s,
                    title = s.label,
                    subtitle = null,
                    onClick = { vm.setSchool(s) },
                    radioColors = radioColors,
                )
            }
        }

        NightCard {
            SectionTitle("Hijri date adjustment")
            Text(
                "Move the calculated Hijri date to match your local moon sighting.",
                color = Muted,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = { vm.setHijriOffset(settings.hijriOffset - 1) },
                    enabled = settings.hijriOffset > HijriCalendar.MIN_OFFSET,
                ) { Text("−1 day", color = NeonGreen) }
                Spacer(Modifier.width(12.dp))
                val o = settings.hijriOffset
                Text(if (o == 0) "No change" else "%+d day%s".format(o, if (abs(o) == 1) "" else "s"), color = Cyan)
                Spacer(Modifier.width(12.dp))
                OutlinedButton(
                    onClick = { vm.setHijriOffset(settings.hijriOffset + 1) },
                    enabled = settings.hijriOffset < HijriCalendar.MAX_OFFSET,
                ) { Text("+1 day", color = NeonGreen) }
            }
        }

        TimeZoneCard(settings, vm, fieldColors)

        AlertsCard(settings, vm)
    }
}

private fun abs(i: Int) = if (i < 0) -i else i

@Composable
private fun ChoiceRow(
    selected: Boolean,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    radioColors: androidx.compose.material3.RadioButtonColors,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null, colors = radioColors)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, color = if (selected) NeonGreen else TextBright)
            subtitle?.let { Text(it, color = Muted, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

@Composable
private fun TimeZoneCard(
    settings: AppSettings,
    vm: MainViewModel,
    fieldColors: androidx.compose.material3.TextFieldColors,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val matches = remember(query) { TimeZoneOptions.search(query) }
    NightCard {
        SectionTitle("Time zone")
        val current = settings.timeZoneId
        Text(
            if (current == null) "Using this phone's time zone: ${settings.zone.id}"
            else "Chosen: ${TimeZoneOptions.label(current)}",
            color = TextBright,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "If this time zone doesn’t match your prayer location, change it here. Neither ZIP nor phone location changes your time zone automatically.",
            color = Muted,
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search, for example London or Asia/Riyadh") },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
        )
        matches.forEach { id ->
            Text(
                TimeZoneOptions.label(id),
                color = Cyan,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        vm.setTimeZone(id)
                        query = ""
                    }
                    .padding(vertical = 10.dp),
            )
        }
        if (query.isNotBlank() && matches.isEmpty()) {
            Text("No zone matches that.", color = Muted, style = MaterialTheme.typography.bodySmall)
        }
        if (current != null) {
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = { vm.setTimeZone(null) }) { Text("Use this phone's time zone", color = NeonGreen) }
        }
    }
}

@Composable
private fun AlertsCard(settings: AppSettings, vm: MainViewModel) {
    val context = LocalContext.current
    var refresh by remember { mutableStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }
    val notificationsOk = remember(refresh) { AlertChannel.notificationsAllowed(context) }
    val exactOk = remember(refresh) { AlertChannel.canScheduleExact(context) }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { refresh++ }

    fun askNotifications() {
        if (Build.VERSION.SDK_INT >= 33) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            context.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    NightCard {
        SectionTitle("Adhan alerts")
        var channelError by rememberSaveable { mutableStateOf(false) }
        if (channelError) Text("Open Android Settings → Apps → Akbar Academy → Notifications to change sound and vibration.", color = Cyan)
        Text("Custom sound and vibration use a separate Android channel for that prayer and its advance notice. Check its settings before relying on it.", color = Muted)
        Text(
            "A notification at each time you turn on. All five prayers are on by default, sunrise is off. " +
                "The sound is your phone's own notification sound. No adhan recording is included.",
            color = Muted,
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(Modifier.height(8.dp))
        TimeName.entries.forEach { name ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(name.english, color = TextBright)
                    if (!name.isPrayer) Text("Not a prayer time", color = Muted, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = name in settings.alertsEnabled,
                    onCheckedChange = { on ->
                        vm.setAlertEnabled(name, on)
                        if (on && !notificationsOk) askNotifications()
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Night,
                        checkedTrackColor = NeonGreen,
                        uncheckedThumbColor = Muted,
                        uncheckedTrackColor = Night,
                        uncheckedBorderColor = NightLine,
                    ),
                )
            }
            if (name.isPrayer && name in settings.alertsEnabled) {
                val custom = name in settings.customChannels
                TextButton(onClick = {
                    if (!custom) AlertChannel.create(context, name)
                    vm.setCustomChannel(name, !custom)
                }) { Text(if (custom) "Use shared settings for ${name.english}" else "Customize ${name.english} sound and vibration", color = Cyan) }
                if (custom) OutlinedButton(onClick = {
                    AlertChannel.create(context, name)
                    channelError = runCatching {
                        context.startActivity(Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            .putExtra(Settings.EXTRA_CHANNEL_ID, AlertChannel.idFor(name)))
                    }.isFailure
                }) { Text("Open ${name.english} sound and vibration", color = NeonGreen) }
            }
        }
        Spacer(Modifier.height(12.dp))
        AdhanPreviewOptions(settings, vm::setAdhanSelection)
        SectionTitle("Advance reminder")
        Text("Extra notice before enabled prayers, excluding sunrise. Battery saving may delay or skip this notice. Prayer-time alerts stay on.", color = Muted)
        com.victorious.akbaracademy.prayer.AlertPlanner.leads.forEach { minutes ->
            ChoiceRow(settings.advanceMinutes == minutes,
                if (minutes == 0) "Off" else "$minutes minutes before",
                null, { vm.setAdvance(minutes) }, RadioButtonDefaults.colors(selectedColor = NeonGreen))
        }
        if (!settings.hasLocation) {
            Spacer(Modifier.height(6.dp))
            Text("Set your location above, or no alert can be scheduled.", color = Cyan, style = MaterialTheme.typography.bodySmall)
        }
        if (!notificationsOk) {
            Spacer(Modifier.height(8.dp))
            Text("Notifications are not allowed yet, so alerts will not show.", color = Cyan, style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = { askNotifications() },
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Night),
            ) { Text("Allow notifications") }
        }
        if (!exactOk) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Exact alarms are not allowed, so alerts can come a few minutes late.",
                color = Cyan,
                style = MaterialTheme.typography.bodySmall,
            )
            OutlinedButton(onClick = {
                if (Build.VERSION.SDK_INT >= 31) {
                    context.startActivity(
                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + context.packageName))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            }) { Text("Allow exact alarms", color = NeonGreen) }
        }
    }
}
