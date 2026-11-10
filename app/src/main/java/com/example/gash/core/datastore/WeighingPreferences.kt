package com.example.gash.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.gash.domain.model.RfidReaderType
import com.example.gash.domain.model.WeighingSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.weighingDataStore by preferencesDataStore(name = "weighing_prefs")

@Singleton
class WeighingPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val settings: Flow<WeighingSettings> = context.weighingDataStore.data.map { it.toSettings() }

    suspend fun save(settings: WeighingSettings) {
        context.weighingDataStore.edit { prefs ->
            prefs[MIN_WEIGHT] = settings.minAnimalWeightKg
            prefs[TOLERANCE] = settings.toleranceKg
            prefs[AVERAGE_SECONDS] = settings.averageSeconds
            prefs[SAMPLES_PER_SECOND] = settings.samplesPerSecond
            prefs[TAG_WAIT] = settings.tagWaitSeconds
            prefs[RECENT_COUNT] = settings.recentRecordsCount
            prefs[RFID_ENABLED] = settings.rfidEnabled
            prefs[RFID_READER] = settings.rfidReader.name
            prefs[SCALE_OCTET] = settings.scaleLastOctet
            prefs[RFID_OCTET] = settings.rfidLastOctet
            prefs[SCALE_PORT] = settings.scalePort
            prefs[RFID_PORT] = settings.rfidPort
        }
    }

    private fun Preferences.toSettings(): WeighingSettings {
        val d = WeighingSettings.DEFAULT
        return WeighingSettings(
            minAnimalWeightKg = this[MIN_WEIGHT] ?: d.minAnimalWeightKg,
            toleranceKg = this[TOLERANCE] ?: d.toleranceKg,
            averageSeconds = this[AVERAGE_SECONDS] ?: d.averageSeconds,
            samplesPerSecond = this[SAMPLES_PER_SECOND] ?: d.samplesPerSecond,
            tagWaitSeconds = this[TAG_WAIT] ?: d.tagWaitSeconds,
            recentRecordsCount = this[RECENT_COUNT] ?: d.recentRecordsCount,
            rfidEnabled = this[RFID_ENABLED] ?: d.rfidEnabled,
            rfidReader = this[RFID_READER]
                ?.let { name -> RfidReaderType.entries.firstOrNull { it.name == name } }
                ?: d.rfidReader,
            scaleLastOctet = this[SCALE_OCTET] ?: d.scaleLastOctet,
            rfidLastOctet = this[RFID_OCTET] ?: d.rfidLastOctet,
            scalePort = this[SCALE_PORT] ?: d.scalePort,
            rfidPort = this[RFID_PORT] ?: d.rfidPort
        ).sanitized()
    }

    private companion object {
        val MIN_WEIGHT = floatPreferencesKey("min_animal_weight")
        val TOLERANCE = floatPreferencesKey("tolerance")
        val AVERAGE_SECONDS = floatPreferencesKey("average_seconds")
        val SAMPLES_PER_SECOND = floatPreferencesKey("samples_per_second")
        val TAG_WAIT = intPreferencesKey("tag_wait_seconds")
        val RECENT_COUNT = intPreferencesKey("recent_records_count")
        val RFID_ENABLED = booleanPreferencesKey("rfid_enabled")
        val RFID_READER = stringPreferencesKey("rfid_reader")
        val SCALE_OCTET = intPreferencesKey("scale_last_octet")
        val RFID_OCTET = intPreferencesKey("rfid_last_octet")
        val SCALE_PORT = intPreferencesKey("scale_port")
        val RFID_PORT = intPreferencesKey("rfid_port")
    }
}
