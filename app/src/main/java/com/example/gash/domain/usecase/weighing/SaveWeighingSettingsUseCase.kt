package com.example.gash.domain.usecase.weighing

import com.example.gash.domain.model.WeighingSettings
import com.example.gash.domain.repository.WeighingSettingsRepository
import javax.inject.Inject

class SaveWeighingSettingsUseCase @Inject constructor(
    private val repository: WeighingSettingsRepository
) {
    suspend operator fun invoke(settings: WeighingSettings) = repository.save(settings)
}
