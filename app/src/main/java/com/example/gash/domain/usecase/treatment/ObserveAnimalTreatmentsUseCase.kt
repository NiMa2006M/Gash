package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.model.AnimalTreatment
import com.example.gash.domain.repository.TreatmentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAnimalTreatmentsUseCase @Inject constructor(
    private val repository: TreatmentRepository
) {
    operator fun invoke(animalId: Long): Flow<List<AnimalTreatment>> = repository.observeAnimalTreatments(animalId)
}
