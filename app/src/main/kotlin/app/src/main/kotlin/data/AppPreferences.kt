package com.example.arisanku.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class AppPreferences(context: Context) {
    private val dataStore = context.dataStore

    private val IS_ADMIN = booleanPreferencesKey("is_admin")

    val isAdmin: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[IS_ADMIN] ?: false
    }

    suspend fun setAdmin(value: Boolean) {
        dataStore.edit { prefs ->
            prefs[IS_ADMIN] = value
        }
    }
}

