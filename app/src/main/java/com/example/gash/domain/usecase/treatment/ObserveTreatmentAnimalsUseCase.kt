package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.model.TreatmentAnimal
import com.example.gash.domain.repository.TreatmentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveTreatmentAnimalsUseCase @Inject constructor(
    private val repository: TreatmentRepository
) {
    operator fun invoke(operationId: Long): Flow<List<TreatmentAnimal>> =
        repository.observeOperationAnimals(operationId)
}
