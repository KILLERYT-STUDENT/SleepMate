package com.sleepmate.app.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Singleton DataStore instance scoped to the application. */
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sleep_mate_prefs")

/**
 * Manages user preferences using Jetpack DataStore.
 * Persists the selected [SleepAction] between app launches.
 */
class PreferencesManager(private val context: Context) {

    companion object {
        private val SLEEP_ACTION_KEY = stringPreferencesKey("sleep_action")
    }

    /** Flow of the currently saved sleep action. Defaults to [SleepAction.OFF_BOTH]. */
    val sleepAction: Flow<SleepAction> = context.dataStore.data.map { prefs ->
        val actionName = prefs[SLEEP_ACTION_KEY] ?: SleepAction.OFF_BOTH.name
        try {
            SleepAction.valueOf(actionName)
        } catch (_: IllegalArgumentException) {
            SleepAction.OFF_BOTH
        }
    }

    /** Saves the selected sleep action to persistent storage. */
    suspend fun setSleepAction(action: SleepAction) {
        context.dataStore.edit { prefs ->
            prefs[SLEEP_ACTION_KEY] = action.name
        }
    }
}
