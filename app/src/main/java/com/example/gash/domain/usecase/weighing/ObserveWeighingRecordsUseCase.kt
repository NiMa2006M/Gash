package com.example.gash.domain.usecase.weighing

import com.example.gash.domain.model.WeighingRecord
import com.example.gash.domain.repository.WeighingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveWeighingRecordsUseCase @Inject constructor(
    private val repository: WeighingRepository
) {
    operator fun invoke(sessionId: Long): Flow<List<WeighingRecord>> = repository.observeRecords(sessionId)
}
