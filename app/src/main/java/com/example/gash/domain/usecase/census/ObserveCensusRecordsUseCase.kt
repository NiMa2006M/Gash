package com.example.gash.domain.usecase.census

import com.example.gash.domain.model.CensusRecord
import com.example.gash.domain.repository.CensusRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveCensusRecordsUseCase @Inject constructor(
    private val repository: CensusRepository
) {
    operator fun invoke(operationId: Long): Flow<List<CensusRecord>> =
        repository.observeRecords(operationId)
}
