package com.example.gash.domain.usecase.census

import com.example.gash.domain.model.Animal
import com.example.gash.domain.repository.AnimalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject


class ObserveCensusExpectedAnimalsUseCase @Inject constructor(
    private val animalRepository: AnimalRepository
) {
    operator fun invoke(herdId: Long): Flow<List<Animal>> =
        animalRepository.observeAnimalsByHerd(herdId).map { animals ->
            animals.filter { it.expiredAt == null && !it.activeRfidCode.isNullOrBlank() }
        }
}
