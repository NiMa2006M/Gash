package com.example.gash.domain.usecase.census

import com.example.gash.domain.repository.CensusRepository
import javax.inject.Inject

class CancelCensusOperationUseCase @Inject constructor(
    private val repository: CensusRepository
) {
    suspend operator fun invoke(operationId: Long) = repository.deleteOperation(operationId)
}
