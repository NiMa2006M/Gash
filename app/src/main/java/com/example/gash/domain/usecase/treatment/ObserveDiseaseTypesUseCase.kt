package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.model.DiseaseType
import com.example.gash.domain.repository.TreatmentCatalogRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveDiseaseTypesUseCase @Inject constructor(
    private val repository: TreatmentCatalogRepository
) {
    operator fun invoke(): Flow<List<DiseaseType>> = repository.observeDiseases()
}
