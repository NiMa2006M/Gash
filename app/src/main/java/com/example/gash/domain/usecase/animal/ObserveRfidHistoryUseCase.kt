package com.example.gash.domain.usecase.animal

import com.example.gash.domain.model.RfidTagAssignment
import com.example.gash.domain.repository.RfidTagRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveRfidHistoryUseCase @Inject constructor(
    private val repository: RfidTagRepository
) {
    operator fun invoke(animalId: Long): Flow<List<RfidTagAssignment>> = repository.observeHistory(animalId)
}
