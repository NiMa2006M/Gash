package com.example.gash.domain.usecase.animal

import com.example.gash.domain.error.DomainError
import com.example.gash.domain.repository.AnimalRepository
import com.example.gash.domain.repository.RfidTagRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class RemoveRfidTagUseCase @Inject constructor(
    private val animalRepository: AnimalRepository,
    private val rfidTagRepository: RfidTagRepository
) {
    suspend operator fun invoke(animalId: Long): Result<Unit> {
        val animal = animalRepository.getAnimal(animalId)
            ?: return Result.failure(DomainError.AnimalNotFound)
        if (animal.expiredAt != null) {
            return Result.failure(DomainError.AnimalExpired)
        }
        return try {
            rfidTagRepository.unassignActiveTagOfAnimal(animalId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(DomainError.RfidAssignmentFailed(e))
        }
    }
}
