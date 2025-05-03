package com.example.sonicpayupi.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension property for Context to create a single DataStore instance
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("sonicpay_preferences")

class SessionManager(private val context: Context) {

    // Define keys
    companion object {
        private val IS_REGISTERED = booleanPreferencesKey("is_registered")
        private val USER_PHONE = stringPreferencesKey("user_phone")
        private val USER_NAME = stringPreferencesKey("user_name")
        private val USER_EMAIL = stringPreferencesKey("user_email")
    }

    // Save registration status and user data
    suspend fun saveUserSession(isRegistered: Boolean, phone: String, name: String, email: String) {
        context.dataStore.edit { preferences ->
            preferences[IS_REGISTERED] = isRegistered
            preferences[USER_PHONE] = phone
            preferences[USER_NAME] = name
            preferences[USER_EMAIL] = email
        }
    }

    // Check if user is registered
    val isUserRegistered: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_REGISTERED] ?: false
    }

    // Get user details
    val userPhone: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[USER_PHONE] ?: ""
    }

    val userName: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[USER_NAME] ?: ""
    }

    val userEmail: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[USER_EMAIL] ?: ""
    }

    // Clear session (for logout functionality)
    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences[IS_REGISTERED] = false
            preferences.remove(USER_PHONE)
            preferences.remove(USER_NAME)
            preferences.remove(USER_EMAIL)
        }
    }
}
