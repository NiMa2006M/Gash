package com.example.gash.domain.usecase.weighing

import com.example.gash.domain.model.WeighingSettings
import com.example.gash.domain.repository.WeighingSettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveWeighingSettingsUseCase @Inject constructor(
    private val repository: WeighingSettingsRepository
) {
    operator fun invoke(): Flow<WeighingSettings> = repository.settings
}
