package com.example.gash.domain.usecase.weighing

import com.example.gash.domain.model.WeighingSession
import com.example.gash.domain.repository.WeighingRepository
import javax.inject.Inject

class GetOpenWeighingSessionUseCase @Inject constructor(
    private val repository: WeighingRepository
) {
    suspend operator fun invoke(): WeighingSession? = repository.getOpenSession()
}
