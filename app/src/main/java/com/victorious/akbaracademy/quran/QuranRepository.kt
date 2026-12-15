package com.victorious.akbaracademy.quran

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.quranStore: DataStore<Preferences> by preferencesDataStore(name = "akbar_quran")

object QuranAssets {
    const val ARABIC = "quran/quran-uthmani.txt"
    const val ENGLISH = "quran/en.pickthall.txt"
    const val METADATA = "quran/quran-data.xml"

    private fun Context.readAsset(path: String): String =
        assets.open(path).use { it.readBytes().toString(Charsets.UTF_8) }

    suspend fun load(context: Context): QuranBook = withContext(Dispatchers.IO) {
        QuranParser.build(context.readAsset(ARABIC), context.readAsset(ENGLISH), context.readAsset(METADATA))
    }

    /** The Tanzil copyright notice, read from the bundled file so it is always shown as shipped. */
    suspend fun tanzilNotice(context: Context): List<String> = withContext(Dispatchers.IO) {
        QuranParser.notice(context.readAsset(ARABIC))
    }
}

data class QuranPrefs(
    /** 0 means nothing read yet. */
    val lastSurah: Int = 0,
    val lastAyah: Int = 1,
    val arabicSizeSp: Float = DEFAULT_SIZE,
    val showAllTranslations: Boolean = false,
) {
    companion object {
        const val MIN_SIZE = 20f
        const val MAX_SIZE = 48f
        const val DEFAULT_SIZE = 28f
    }
}

/** Reading position, text size and the Pickthall switch. Stored on the phone only. */
class QuranPrefsRepository(private val context: Context) {
    private object Keys {
        val SURAH = intPreferencesKey("last_surah")
        val AYAH = intPreferencesKey("last_ayah")
        val SIZE = floatPreferencesKey("arabic_size_sp")
        val SHOW_ALL = booleanPreferencesKey("show_all_translations")
    }

    val prefs: Flow<QuranPrefs> = context.quranStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { p ->
            QuranPrefs(
                lastSurah = p[Keys.SURAH] ?: 0,
                lastAyah = p[Keys.AYAH] ?: 1,
                arabicSizeSp = (p[Keys.SIZE] ?: QuranPrefs.DEFAULT_SIZE)
                    .coerceIn(QuranPrefs.MIN_SIZE, QuranPrefs.MAX_SIZE),
                showAllTranslations = p[Keys.SHOW_ALL] ?: false,
            )
        }

    suspend fun saveLastRead(surah: Int, ayah: Int) {
        context.quranStore.edit { it[Keys.SURAH] = surah; it[Keys.AYAH] = ayah }
    }

    suspend fun setArabicSize(sp: Float) {
        context.quranStore.edit { it[Keys.SIZE] = sp.coerceIn(QuranPrefs.MIN_SIZE, QuranPrefs.MAX_SIZE) }
    }

    suspend fun setShowAll(show: Boolean) {
        context.quranStore.edit { it[Keys.SHOW_ALL] = show }
    }
}
