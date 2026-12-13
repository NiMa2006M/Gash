package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.model.TreatmentHistoryItem
import com.example.gash.domain.repository.TreatmentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveTreatmentHistoryUseCase @Inject constructor(
    private val repository: TreatmentRepository
) {
    operator fun invoke(): Flow<List<TreatmentHistoryItem>> = repository.observeHistory()
}
