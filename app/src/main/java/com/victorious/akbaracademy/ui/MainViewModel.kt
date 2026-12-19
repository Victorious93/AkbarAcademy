package com.victorious.akbaracademy.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.batoulapps.adhan2.CalculationMethod
import com.victorious.akbaracademy.alerts.AlertScheduler
import com.victorious.akbaracademy.alerts.AdhanTrack
import com.victorious.akbaracademy.data.AppSettings
import com.victorious.akbaracademy.data.LocationSource
import com.victorious.akbaracademy.data.SettingsRepository
import com.victorious.akbaracademy.hijri.HijriCalendar
import com.victorious.akbaracademy.location.DeviceLocation
import com.victorious.akbaracademy.prayer.AsrSchool
import com.victorious.akbaracademy.prayer.TimeName
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SettingsRepository(app)

    /** null while the saved settings are still loading. */
    val settings: StateFlow<AppSettings?> = repo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        // Any change that affects alert times sets the next alarm again.
        viewModelScope.launch {
            settings.filterNotNull().distinctUntilChanged().collect { AlertScheduler.reschedule(getApplication(), it) }
        }
    }

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _locating = MutableStateFlow(false)
    val locating: StateFlow<Boolean> = _locating.asStateFlow()

    fun clearMessage() { _message.value = null }

    fun useDeviceLocation() {
        if (_locating.value) return
        viewModelScope.launch {
            _locating.value = true
            val loc = DeviceLocation.current(getApplication())
            _locating.value = false
            if (loc == null) {
                _message.value = "No recent location fix. Your saved location was not changed. Check Android Location or try outdoors."
            } else {
                repo.setLocation(loc.latitude, loc.longitude, LocationSource.DEVICE)
                val accuracy = if (loc.accuracy <= 100f) "within about ${loc.accuracy.toInt().coerceAtLeast(1)} m" else "within about %.1f km".format(loc.accuracy / 1000f)
                _message.value = "Location saved on this phone ($accuracy)."
            }
        }
    }

    private val _zipSaveError = MutableStateFlow<String?>(null)
    val zipSaveError: StateFlow<String?> = _zipSaveError.asStateFlow()

    fun clearZipSaveError() { _zipSaveError.value = null }

    internal fun setZipLocation(place: com.victorious.akbaracademy.location.UsZipPlace, onSaved: () -> Unit) {
        if (!_locating.compareAndSet(false, true)) return
        clearZipSaveError()
        viewModelScope.launch {
            try {
                repo.setLocation(place.latitude, place.longitude, LocationSource.US_ZIP, place.zip)
            } catch (_: IOException) {
                _zipSaveError.value = "Could not save this ZIP. Your previous location was not changed."
                return@launch
            } finally {
                _locating.value = false
            }
            _message.value = "Prayer location saved for ZIP ${place.zip}."
            onSaved()
        }
    }

    /** Returns an error message, or null if saved. */
    fun setManualLocation(latText: String, lonText: String): String? {
        val lat = latText.trim().replace(',', '.').toDoubleOrNull()
        val lon = lonText.trim().replace(',', '.').toDoubleOrNull()
        if (lat == null || lat !in -90.0..90.0) return "Latitude must be a number from -90 to 90."
        if (lon == null || lon !in -180.0..180.0) return "Longitude must be a number from -180 to 180."
        viewModelScope.launch {
            repo.setLocation(lat, lon, LocationSource.MANUAL)
            _message.value = "Location saved on this phone."
        }
        return null
    }

    fun setMethod(method: CalculationMethod) { viewModelScope.launch { repo.setMethod(method) } }
    fun setSchool(school: AsrSchool) { viewModelScope.launch { repo.setSchool(school) } }
    fun setTimeZone(id: String?) { viewModelScope.launch { repo.setTimeZone(id) } }
    fun setCustomChannel(name: TimeName, enabled: Boolean) {
        viewModelScope.launch { repo.setCustomChannel(name, enabled) }
    }
    internal fun setAdhanSelection(prayer: TimeName, track: AdhanTrack?) {
        viewModelScope.launch { repo.setAdhanSelection(prayer, track) }
    }

    fun setAdvance(minutes: Int) { viewModelScope.launch { repo.setAdvance(minutes) } }
    fun setAlertEnabled(name: TimeName, enabled: Boolean) { viewModelScope.launch { repo.setAlertEnabled(name, enabled) } }
    fun setHijriOffset(offset: Int) {
        viewModelScope.launch {
            repo.setHijriOffset(offset.coerceIn(HijriCalendar.MIN_OFFSET, HijriCalendar.MAX_OFFSET))
        }
    }
}
