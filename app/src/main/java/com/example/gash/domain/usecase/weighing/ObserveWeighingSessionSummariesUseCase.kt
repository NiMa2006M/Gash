package com.example.gash.domain.usecase.weighing

import com.example.gash.domain.model.WeighingSessionSummary
import com.example.gash.domain.repository.WeighingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveWeighingSessionSummariesUseCase @Inject constructor(
    private val repository: WeighingRepository
) {
    operator fun invoke(): Flow<List<WeighingSessionSummary>> = repository.observeSessionSummaries()
}
