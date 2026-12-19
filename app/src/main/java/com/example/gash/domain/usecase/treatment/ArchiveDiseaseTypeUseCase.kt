package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.repository.TreatmentCatalogRepository
import javax.inject.Inject

class ArchiveDiseaseTypeUseCase @Inject constructor(
    private val repository: TreatmentCatalogRepository
) {
    suspend operator fun invoke(diseaseTypeId: Long) = repository.archiveDisease(diseaseTypeId)
}