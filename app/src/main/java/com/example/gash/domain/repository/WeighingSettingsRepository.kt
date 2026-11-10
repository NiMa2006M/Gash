package com.example.gash.domain.repository

import com.example.gash.domain.model.WeighingSettings
import kotlinx.coroutines.flow.Flow

interface WeighingSettingsRepository {
    val settings: Flow<WeighingSettings>
    suspend fun save(settings: WeighingSettings)
}
