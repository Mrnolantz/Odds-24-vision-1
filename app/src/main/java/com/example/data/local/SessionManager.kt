package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "odds24_prefs")

class SessionManager(private val context: Context) {
    private object Keys {
        val LOGGED_IN_USER_ID = intPreferencesKey("logged_in_user_id")
        val AUTO_LIVE_TICKER = booleanPreferencesKey("auto_live_ticker")
    }

    val loggedInUserId: Flow<Int?> = context.dataStore.data.map { prefs ->
        val id = prefs[Keys.LOGGED_IN_USER_ID] ?: -1
        if (id > 0) id else null
    }

    val autoLiveTicker: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.AUTO_LIVE_TICKER] ?: true
    }

    suspend fun setLoggedInUserId(userId: Int?) {
        context.dataStore.edit { prefs ->
            if (userId == null) {
                prefs.remove(Keys.LOGGED_IN_USER_ID)
            } else {
                prefs[Keys.LOGGED_IN_USER_ID] = userId
            }
        }
    }

    suspend fun setAutoLiveTicker(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_LIVE_TICKER] = enabled
        }
    }
}
