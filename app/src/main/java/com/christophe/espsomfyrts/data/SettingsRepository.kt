package com.christophe.espsomfyrts.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "espsomfy_settings")

class SettingsRepository(private val context: Context) {

    companion object {
        private val KEY_HOST = stringPreferencesKey("host")
        private val KEY_PORT = stringPreferencesKey("port")
        const val DEFAULT_PORT = "8081"
    }

    suspend fun getHost(): String =
        context.dataStore.data.map { it[KEY_HOST] ?: "" }.first()

    suspend fun getPort(): String =
        context.dataStore.data.map { it[KEY_PORT] ?: DEFAULT_PORT }.first()

    suspend fun save(host: String, port: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_HOST] = host
            prefs[KEY_PORT] = port
        }
    }
}
