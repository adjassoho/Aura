package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_profile")

data class UserProfile(
    val name: String = "",
    val mtnNumber: String = "",
    val moovNumber: String = "",
    val celtiisNumber: String = "",
    val whatsapp: String = "",
    val isConfigured: Boolean = false
)

class UserProfileRepository(private val context: Context) {
    companion object {
        val NAME_KEY = stringPreferencesKey("name")
        val MTN_KEY = stringPreferencesKey("mtn")
        val MOOV_KEY = stringPreferencesKey("moov")
        val CELTIIS_KEY = stringPreferencesKey("celtiis")
        val WHATSAPP_KEY = stringPreferencesKey("whatsapp")
        val CONFIGURED_KEY = booleanPreferencesKey("configured")
    }

    val userProfileFlow: Flow<UserProfile> = context.dataStore.data.map { preferences ->
        UserProfile(
            name = preferences[NAME_KEY] ?: "",
            mtnNumber = preferences[MTN_KEY] ?: "",
            moovNumber = preferences[MOOV_KEY] ?: "",
            celtiisNumber = preferences[CELTIIS_KEY] ?: "",
            whatsapp = preferences[WHATSAPP_KEY] ?: "",
            isConfigured = preferences[CONFIGURED_KEY] ?: false
        )
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.dataStore.edit { preferences ->
            preferences[NAME_KEY] = profile.name
            preferences[MTN_KEY] = profile.mtnNumber
            preferences[MOOV_KEY] = profile.moovNumber
            preferences[CELTIIS_KEY] = profile.celtiisNumber
            preferences[WHATSAPP_KEY] = profile.whatsapp
            preferences[CONFIGURED_KEY] = true
        }
    }
}
