package com.example.gash.domain.usecase.weighing

import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.Animal
import com.example.gash.domain.model.AnimalTags
import com.example.gash.domain.model.ImportedWeightRow
import com.example.gash.domain.model.WeighingImportResult
import com.example.gash.domain.repository.AnimalRepository
import com.example.gash.domain.repository.HerdRepository
import com.example.gash.domain.repository.RfidTagRepository
import com.example.gash.domain.repository.WeighingRepository
import com.example.gash.domain.transaction.TransactionRunner
import com.example.gash.domain.usecase.animal.RegisterAnimalUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import kotlin.math.roundToLong

class ImportWeighingSessionUseCase @Inject constructor(
    private val herdRepository: HerdRepository,
    private val animalRepository: AnimalRepository,
    private val rfidTagRepository: RfidTagRepository,
    private val registerAnimal: RegisterAnimalUseCase,
    private val weighingRepository: WeighingRepository,
    private val transactionRunner: TransactionRunner
) {
    suspend operator fun invoke(
        herdId: Long,
        sessionAtMillis: Long,
        rows: List<ImportedWeightRow>
    ): Result<WeighingImportResult> {
        return try {
            if (rows.isEmpty()) throw DomainError.NoValidImportRows
            val activeAnimals = animalRepository.observeAnimals().first().filter { it.expiredAt == null }
            val tagIndex = buildTagIndex(activeAnimals)
            Result.success(transactionRunner.run { importRows(herdId, sessionAtMillis, rows, tagIndex) })
        } catch (e: CancellationException) {
            throw e
        } catch (e: DomainError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(DomainError.Unknown(e))
        }
    }

    private suspend fun importRows(
        herdId: Long,
        sessionAt: Long,
        rows: List<ImportedWeightRow>,
        tagIndex: Map<String, List<Animal>>
    ): WeighingImportResult {
        val herd = herdRepository.getHerd(herdId) ?: throw DomainError.WeighingHerdNotFound

        val sessionId = weighingRepository.createImportedSession(herd, sessionAt)
        val weighedAnimalIds = HashSet<Long>()
        var newAnimals = 0
        var ignoredDuplicates = 0
        var skippedExpired = 0

        for (row in rows) {
            val candidates = candidateCodes(row)

            var rfidAnimalId: Long? = null
            var expired = false
            for (code in candidates) {
                val assignedId = rfidTagRepository.findActiveByCode(code)?.animalId ?: continue
                val animal = animalRepository.getAnimal(assignedId) ?: continue
                if (animal.expiredAt != null) expired = true else rfidAnimalId = animal.id
                break
            }
            if (expired) {
                skippedExpired++
                continue
            }

            val matchedId: Long? = rfidAnimalId
                ?: candidates.firstNotNullOfOrNull { code -> pickByTag(tagIndex[normalize(code)], herdId) }
            val animalId: Long = matchedId ?: registerNew(herdId, row.tagCode).also { newAnimals++ }

            if (!weighedAnimalIds.add(animalId)) {
                ignoredDuplicates++
                continue
            }
            weighingRepository.addRecord(sessionId, animalId, round2(row.weightKg), sessionAt)
        }

        if (weighedAnimalIds.isEmpty()) throw DomainError.NoValidImportRows

        return WeighingImportResult(
            sessionId = sessionId,
            weighedCount = weighedAnimalIds.size,
            newAnimalCount = newAnimals,
            ignoredDuplicateCount = ignoredDuplicates,
            skippedExpiredCount = skippedExpired
        )
    }

    private suspend fun registerNew(herdId: Long, code: String): Long {
        val isRfid = code.length == RFID_CODE_LENGTH && code.all { it.isDigit() }
        val result = if (isRfid) {
            registerAnimal(herdId, code, AnimalTags.EMPTY)
        } else {
            registerAnimal(herdId, null, AnimalTags(tag1 = code, tag2 = null, tag3 = null))
        }
        return result.getOrThrow()
    }

    /** اکسل ممکن است صفرهای ابتدای RFID را از سلول عددی انداخته باشد. */
    private fun candidateCodes(row: ImportedWeightRow): List<String> {
        val code = row.tagCode
        val padded = code.padStart(RFID_CODE_LENGTH, '0')
        return if (row.fromNumericCell && code.all { it.isDigit() } && padded != code) listOf(code, padded)
        else listOf(code)
    }

    private fun buildTagIndex(animals: List<Animal>): Map<String, List<Animal>> {
        val index = HashMap<String, MutableList<Animal>>()
        for (animal in animals) {
            listOfNotNull(animal.tag1, animal.tag2, animal.tag3)
                .map(::normalize)
                .filter { it.isNotEmpty() }
                .distinct()
                .forEach { index.getOrPut(it) { mutableListOf() }.add(animal) }
        }
        return index
    }

    private fun pickByTag(matches: List<Animal>?, herdId: Long): Long? {
        if (matches.isNullOrEmpty()) return null
        return (matches.firstOrNull { it.herdId == herdId } ?: matches.first()).id
    }

    private fun normalize(value: String): String =
        value.trim().lowercase()

    private fun round2(value: Double): Double = (value * 100.0).roundToLong() / 100.0

    private companion object {
        const val RFID_CODE_LENGTH = 15
    }
}
