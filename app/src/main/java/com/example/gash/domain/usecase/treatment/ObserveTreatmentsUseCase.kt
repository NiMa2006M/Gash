package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.model.Treatment
import com.example.gash.domain.repository.TreatmentCatalogRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveTreatmentsUseCase @Inject constructor(
    private val repository: TreatmentCatalogRepository
) {
    operator fun invoke(diseaseTypeId: Long): Flow<List<Treatment>> =
        repository.observeTreatments(diseaseTypeId)
}