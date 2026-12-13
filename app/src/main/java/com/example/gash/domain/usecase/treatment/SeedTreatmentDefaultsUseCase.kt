package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.model.DiseaseSeed
import com.example.gash.domain.repository.TreatmentCatalogRepository
import javax.inject.Inject

class SeedTreatmentDefaultsUseCase @Inject constructor(
    private val repository: TreatmentCatalogRepository
) {
    suspend operator fun invoke(seeds: List<DiseaseSeed>): Boolean = repository.seedDefaultsIfEmpty(seeds)
}
