package com.example.gash.domain.usecase.vaccination

import com.example.gash.domain.model.AnimalVaccination
import com.example.gash.domain.repository.VaccinationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAnimalVaccinationsUseCase @Inject constructor(
    private val repository: VaccinationRepository
) {
    operator fun invoke(animalId: Long): Flow<List<AnimalVaccination>> =
        repository.observeAnimalVaccinations(animalId)
}
