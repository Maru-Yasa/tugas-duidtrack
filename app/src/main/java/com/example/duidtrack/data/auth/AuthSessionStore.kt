package com.example.duidtrack.data.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.authDataStore by preferencesDataStore(name = "auth_session")

class AuthSessionStore(
    context: Context
) {
    private val dataStore = context.applicationContext.authDataStore

    val currentUserId: Flow<Long?> = dataStore.data.map { preferences ->
        val userId = preferences[CURRENT_USER_ID]
        userId?.takeIf { it > 0L }
    }

    suspend fun saveCurrentUserId(userId: Long) {
        dataStore.edit { preferences ->
            preferences[CURRENT_USER_ID] = userId
        }
    }

    suspend fun clear() {
        dataStore.edit { preferences ->
            preferences.remove(CURRENT_USER_ID)
        }
    }

    private companion object {
        val CURRENT_USER_ID = longPreferencesKey("current_user_id")
    }
}
