package com.example.gash.domain.usecase.census

import com.example.gash.domain.model.CensusOperationSummary
import com.example.gash.domain.repository.CensusRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCensusOperationSummariesUseCase @Inject constructor(
    private val repository: CensusRepository
) {
    operator fun invoke(): Flow<List<CensusOperationSummary>> = repository.observeFinishedOperationSummaries()
}
