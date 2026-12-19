package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.Treatment
import com.example.gash.domain.repository.TreatmentCatalogRepository
import javax.inject.Inject

class AddTreatmentUseCase @Inject constructor(
    private val repository: TreatmentCatalogRepository
) {
    suspend operator fun invoke(diseaseTypeId: Long, name: String): Result<Treatment> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return Result.failure(DomainError.EmptyTreatmentName)

        val existing = repository.findByName(diseaseTypeId, trimmed)
        return when {
            existing == null -> Result.success(
                Treatment(
                    id = repository.add(diseaseTypeId, trimmed),
                    diseaseTypeId = diseaseTypeId,
                    name = trimmed
                )
            )
            existing.isArchived -> {
                repository.restore(existing.treatment.id, trimmed)
                Result.success(existing.treatment.copy(name = trimmed))
            }
            else -> Result.failure(DomainError.DuplicateTreatmentName)
        }
    }
}