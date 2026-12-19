package com.example.nukemath.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.nukemath.logic.Wattage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/** The app's one DataStore, shared by the app and its instrumented tests. */
val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** What the app remembers between launches. The box time is not saved, as in the iOS app. */
data class Settings(
    /** The user's microwave wattage, or null until they save it the first time. */
    val microwaveWatts: Int?,
    /** The box wattage the user picked last. */
    val boxWatts: Int,
)

/** Reads and writes [Settings], with the same keys and defaults as the iOS app's UserDefaults. */
class SettingsRepository(private val dataStore: DataStore<Preferences>) {
    val settings: Flow<Settings> = dataStore.data
        // A file that can't be read is treated like a fresh install, so the app still opens.
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { preferences ->
            Settings(
                microwaveWatts = preferences[Keys.microwaveWatts],
                boxWatts = preferences[Keys.boxWatts] ?: Wattage.DEFAULT_BOX_WATTS,
            )
        }

    suspend fun setMicrowaveWatts(watts: Int) {
        dataStore.edit { it[Keys.microwaveWatts] = watts }
    }

    suspend fun setBoxWatts(watts: Int) {
        dataStore.edit { it[Keys.boxWatts] = watts }
    }

    /** The same key names the iOS app uses (`StorageKeys`). */
    private object Keys {
        /** The user's microwave wattage (Int). Missing until they save it the first time. */
        val microwaveWatts = intPreferencesKey("microwaveWatts")

        /** The box wattage chip the user picked last (Int). */
        val boxWatts = intPreferencesKey("boxWatts")
    }
}
