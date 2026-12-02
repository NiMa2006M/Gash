package com.example.gash.domain.usecase.weight

import com.example.gash.domain.repository.WeightRecordRepository
import javax.inject.Inject

class DeleteWeightRecordUseCase @Inject constructor(
    private val repository: WeightRecordRepository
) {
    suspend operator fun invoke(animalId: Long, recordId: Long) {
        repository.deleteRecord(animalId, recordId)
    }
}
