package com.mypuskeswan.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("session")

/**
 * Session manager — stores login state (username, name, role) di DataStore.
 * Cookie session Flask disimpan terpisah di RetrofitClient.SimpleCookieJar.
 */
class SessionManager(private val context: Context) {

    companion object {
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_NAME = stringPreferencesKey("name")
        private val KEY_ROLE = stringPreferencesKey("role")
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { it[KEY_IS_LOGGED_IN] ?: false }
    val username: Flow<String> = context.dataStore.data.map { it[KEY_USERNAME] ?: "" }
    val name: Flow<String> = context.dataStore.data.map { it[KEY_NAME] ?: "" }
    val role: Flow<String> = context.dataStore.data.map { it[KEY_ROLE] ?: "" }

    suspend fun saveSession(user: com.mypuskeswan.app.data.dto.UserInfo) {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = true
            prefs[KEY_USERNAME] = user.username
            prefs[KEY_NAME] = user.name
            prefs[KEY_ROLE] = user.role
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
        // Clear cookies too
        RetrofitClient.getCookieJar().clear()
    }
}
