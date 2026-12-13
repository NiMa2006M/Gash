package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.model.TreatmentProtocol
import com.example.gash.domain.repository.TreatmentCatalogRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveTreatmentProtocolsUseCase @Inject constructor(
    private val repository: TreatmentCatalogRepository
) {
    operator fun invoke(diseaseTypeId: Long): Flow<List<TreatmentProtocol>> =
        repository.observeProtocols(diseaseTypeId)
}
