package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.repository.TreatmentCatalogRepository
import javax.inject.Inject

class ArchiveTreatmentUseCase @Inject constructor(
    private val repository: TreatmentCatalogRepository
) {
    suspend operator fun invoke(treatmentId: Long) = repository.archive(treatmentId)
}
