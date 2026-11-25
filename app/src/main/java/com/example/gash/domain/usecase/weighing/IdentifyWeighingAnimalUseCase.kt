package com.example.gash.domain.usecase.weighing

import com.example.gash.core.common.withAsciiDigits
import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.Animal
import com.example.gash.domain.model.HerdMatch
import com.example.gash.domain.model.WeighingIdentity
import com.example.gash.domain.repository.AnimalRepository
import com.example.gash.domain.repository.RfidTagRepository
import com.example.gash.domain.repository.WeightRecordRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class IdentifyWeighingAnimalUseCase @Inject constructor(
    private val animalRepository: AnimalRepository,
    private val rfidTagRepository: RfidTagRepository,
    private val weightRecordRepository: WeightRecordRepository
) {
    suspend fun byRfid(code: String, sessionHerdId: Long?): Result<WeighingIdentity> = guarded {
        val trimmed = code.trim().withAsciiDigits()
        if (trimmed.isEmpty()) throw DomainError.EmptyRfidCode

        val assignment = rfidTagRepository.findActiveByCode(trimmed)
        val animal = assignment?.animalId?.let { animalRepository.getAnimal(it) }
            ?: return@guarded WeighingIdentity.UnknownTag(trimmed)
        classify(animal, sessionHerdId, trimmed)
    }

    suspend fun byAnimal(animalId: Long, sessionHerdId: Long?): Result<WeighingIdentity> = guarded {
        val animal = animalRepository.getAnimal(animalId) ?: throw DomainError.Unknown()
        classify(animal, sessionHerdId, animal.activeRfidCode)
    }

    private suspend fun classify(animal: Animal, sessionHerdId: Long?, rfidCode: String?): WeighingIdentity {
        if (animal.expiredAt != null) return WeighingIdentity.Expired(animal)

        val match = when {
            animal.herdId == null -> HerdMatch.NO_HERD
            animal.herdId == sessionHerdId -> HerdMatch.IN_HERD
            else -> HerdMatch.OTHER_HERD
        }
        val previousWeight = weightRecordRepository.getLatest(animal.id)
        return WeighingIdentity.Known(
            animal = animal,
            herdMatch = match,
            previousWeightKg = previousWeight?.weightKg,
            previousWeightRecordedAt = previousWeight?.recordedAt,
            rfidCode = rfidCode
        )
    }

    private suspend fun guarded(block: suspend () -> WeighingIdentity): Result<WeighingIdentity> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: DomainError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(DomainError.Unknown(e))
        }
    }
}
