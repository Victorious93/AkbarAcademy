package com.victorious.akbaracademy.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.victorious.akbaracademy.quran.QuranAssets
import com.victorious.akbaracademy.quran.QuranBook
import com.victorious.akbaracademy.quran.QuranPrefs
import com.victorious.akbaracademy.quran.QuranPrefsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class QuranViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = QuranPrefsRepository(app)

    private val _book = MutableStateFlow<QuranBook?>(null)

    /** null while the Quran files are loading. */
    val book: StateFlow<QuranBook?> = _book.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /** null while the saved settings are loading. */
    val prefs: StateFlow<QuranPrefs?> = repo.prefs.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        viewModelScope.launch {
            try {
                _book.value = QuranAssets.load(getApplication())
            } catch (e: Exception) {
                _error.value = "The Quran files could not be read: ${e.message}"
            }
        }
    }

    fun saveLastRead(surah: Int, ayah: Int) {
        viewModelScope.launch { repo.saveLastRead(surah, ayah) }
    }

    fun setArabicSize(sp: Float) {
        viewModelScope.launch { repo.setArabicSize(sp) }
    }

    fun setShowAll(show: Boolean) {
        viewModelScope.launch { repo.setShowAll(show) }
    }
}
