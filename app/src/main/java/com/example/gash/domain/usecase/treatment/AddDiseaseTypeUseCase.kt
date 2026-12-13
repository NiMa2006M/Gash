package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.DiseaseType
import com.example.gash.domain.repository.TreatmentCatalogRepository
import javax.inject.Inject

class AddDiseaseTypeUseCase @Inject constructor(
    private val repository: TreatmentCatalogRepository
) {
    suspend operator fun invoke(name: String): Result<DiseaseType> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return Result.failure(DomainError.EmptyDiseaseName)

        val existing = repository.findDiseaseByName(trimmed)
        return when {
            existing == null -> Result.success(DiseaseType(repository.addDisease(trimmed), trimmed))
            existing.isArchived -> {
                repository.restoreDisease(existing.disease.id, trimmed)
                Result.success(DiseaseType(existing.disease.id, trimmed))
            }
            else -> Result.failure(DomainError.DuplicateDiseaseName)
        }
    }
}
