package com.example.gash.domain.usecase.census

import com.example.gash.domain.model.CensusOperation
import com.example.gash.domain.repository.CensusRepository
import javax.inject.Inject

class GetOpenCensusOperationUseCase @Inject constructor(
    private val repository: CensusRepository
) {
    suspend operator fun invoke(): CensusOperation? = repository.getOpenOperation()
}
