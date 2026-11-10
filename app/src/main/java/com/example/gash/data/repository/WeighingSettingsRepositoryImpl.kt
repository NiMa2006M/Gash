package com.example.gash.data.repository

import com.example.gash.core.datastore.WeighingPreferences
import com.example.gash.domain.model.WeighingSettings
import com.example.gash.domain.repository.WeighingSettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class WeighingSettingsRepositoryImpl @Inject constructor(
    private val prefs: WeighingPreferences
) : WeighingSettingsRepository {

    override val settings: Flow<WeighingSettings> = prefs.settings

    override suspend fun save(settings: WeighingSettings) = prefs.save(settings.sanitized())
}
