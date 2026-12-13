package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.repository.TreatmentRepository
import javax.inject.Inject

class DeleteTreatmentOperationUseCase @Inject constructor(
    private val repository: TreatmentRepository
) {
    suspend operator fun invoke(operationId: Long) = repository.deleteOperation(operationId)
}
