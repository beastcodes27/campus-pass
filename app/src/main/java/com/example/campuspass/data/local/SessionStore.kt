package com.example.campuspass.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.campuspass.data.Role
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

data class Session(val token: String, val role: Role)

class SessionStore(private val context: Context) {

    val session: Flow<Session?> = context.sessionDataStore.data.map { prefs ->
        val token = prefs[TOKEN] ?: return@map null
        val role = prefs[ROLE]?.let { runCatching { Role.valueOf(it) }.getOrNull() } ?: return@map null
        Session(token, role)
    }

    suspend fun save(token: String, role: Role) {
        context.sessionDataStore.edit { prefs ->
            prefs[TOKEN] = token
            prefs[ROLE] = role.name
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }

    /** Clears only if [token] is still the stored one, so a fresh login is never wiped. */
    suspend fun clearIfToken(token: String) {
        context.sessionDataStore.edit { prefs ->
            if (prefs[TOKEN] == token) prefs.clear()
        }
    }

    private companion object {
        val TOKEN = stringPreferencesKey("token")
        val ROLE = stringPreferencesKey("role")
    }
}
