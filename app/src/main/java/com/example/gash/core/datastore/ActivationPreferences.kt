package com.example.gash.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "activation_prefs")


@Singleton
class ActivationPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val IS_ACTIVATED = booleanPreferencesKey("is_activated")
        val FARM_NAME = stringPreferencesKey("farm_name")
        val FARM_ID = stringPreferencesKey("farm_id")
        val PHONE_NUMBER = stringPreferencesKey("phone_number")
        val PROFILE_IMAGE_PATH = stringPreferencesKey("profile_image_path")
        val PENDING_NONCE = stringPreferencesKey("pending_nonce")
        val PENDING_PHONE = stringPreferencesKey("pending_phone")
        val PENDING_FARM_ID = stringPreferencesKey("pending_farm_id")
        val PENDING_FAILED_ATTEMPTS = intPreferencesKey("pending_failed_attempts")
    }

    val isActivated: Flow<Boolean> = context.dataStore.data.map { it[Keys.IS_ACTIVATED] ?: false }
    val farmName: Flow<String?> = context.dataStore.data.map { it[Keys.FARM_NAME] }
    val farmId: Flow<String?> = context.dataStore.data.map { it[Keys.FARM_ID] }
    val phoneNumber: Flow<String?> = context.dataStore.data.map { it[Keys.PHONE_NUMBER] }
    val profileImagePath: Flow<String?> = context.dataStore.data.map { it[Keys.PROFILE_IMAGE_PATH] }

    suspend fun saveActivation(farmName: String, farmId: String, phoneNumber: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_ACTIVATED] = true
            prefs[Keys.FARM_NAME] = farmName
            prefs[Keys.FARM_ID] = farmId
            prefs[Keys.PHONE_NUMBER] = phoneNumber
            prefs.remove(Keys.PENDING_NONCE)
            prefs.remove(Keys.PENDING_PHONE)
            prefs.remove(Keys.PENDING_FARM_ID)
            prefs.remove(Keys.PENDING_FAILED_ATTEMPTS)
        }
    }

    suspend fun clearActivation() {
        context.dataStore.edit { it.clear() }
    }

    suspend fun setProfileImagePath(path: String?) {
        context.dataStore.edit { prefs ->
            if (path == null) prefs.remove(Keys.PROFILE_IMAGE_PATH)
            else prefs[Keys.PROFILE_IMAGE_PATH] = path
        }
    }

    suspend fun getPendingActivation(): StoredPendingActivation? {
        val prefs = context.dataStore.data.first()
        val nonce = prefs[Keys.PENDING_NONCE] ?: return null
        val phone = prefs[Keys.PENDING_PHONE] ?: return null
        val farmId = prefs[Keys.PENDING_FARM_ID] ?: return null
        return StoredPendingActivation(nonce, phone, farmId, prefs[Keys.PENDING_FAILED_ATTEMPTS] ?: 0)
    }

    suspend fun savePendingActivation(nonce: String, phoneNumber: String, farmId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PENDING_NONCE] = nonce
            prefs[Keys.PENDING_PHONE] = phoneNumber
            prefs[Keys.PENDING_FARM_ID] = farmId
            prefs[Keys.PENDING_FAILED_ATTEMPTS] = 0
        }
    }

    suspend fun incrementFailedAttempts(): Int {
        var result = 0
        context.dataStore.edit { prefs ->
            result = (prefs[Keys.PENDING_FAILED_ATTEMPTS] ?: 0) + 1
            prefs[Keys.PENDING_FAILED_ATTEMPTS] = result
        }
        return result
    }

    suspend fun clearPendingActivation() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.PENDING_NONCE)
            prefs.remove(Keys.PENDING_PHONE)
            prefs.remove(Keys.PENDING_FARM_ID)
            prefs.remove(Keys.PENDING_FAILED_ATTEMPTS)
        }
    }
}

data class StoredPendingActivation(
    val nonce: String,
    val phoneNumber: String,
    val farmId: String,
    val failedAttempts: Int
)