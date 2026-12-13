package com.example.gash.domain.usecase.treatment

import com.example.gash.core.common.withAsciiDigits
import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.Animal
import com.example.gash.domain.repository.AnimalRepository
import com.example.gash.domain.repository.TreatmentRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class FindAnimalByPlaqueUseCase @Inject constructor(
    private val treatmentRepository: TreatmentRepository,
    private val animalRepository: AnimalRepository
) {
    suspend operator fun invoke(plaque: String): Result<Animal> {
        val code = plaque.trim().withAsciiDigits()
        if (code.isEmpty()) return Result.failure(DomainError.EmptyRfidCode)
        return try {
            val ids = treatmentRepository.findActiveAnimalIdsByPlaque(code)
            when {
                ids.isEmpty() -> Result.failure(DomainError.PlaqueNotFound)
                ids.size > 1 -> Result.failure(DomainError.AmbiguousPlaque)
                else -> animalRepository.getAnimal(ids.first())
                    ?.let { Result.success(it) }
                    ?: Result.failure(DomainError.AnimalNotFound)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(DomainError.Unknown(e))
        }
    }
}
