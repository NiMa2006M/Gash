package com.example.gash.domain.usecase.census

import com.example.gash.core.common.withAsciiDigits
import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.AnimalTags
import com.example.gash.domain.model.CensusRecord
import com.example.gash.domain.model.CensusRecordStatus
import com.example.gash.domain.model.CensusScanOutcome
import com.example.gash.domain.model.SurplusReason
import com.example.gash.domain.repository.AnimalRepository
import com.example.gash.domain.repository.CensusRepository
import com.example.gash.domain.repository.RfidTagRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class RegisterCensusScanUseCase @Inject constructor(
    private val censusRepository: CensusRepository,
    private val rfidTagRepository: RfidTagRepository,
    private val animalRepository: AnimalRepository
) {
    suspend operator fun invoke(
        operationId: Long,
        rfidCode: String,
        readAt: Long? = null
    ): Result<CensusScanOutcome> {
        return try {
            val code = rfidCode.trim().withAsciiDigits()
            if (code.isEmpty()) throw DomainError.EmptyRfidCode

            val operation = censusRepository.getOperation(operationId)
            if (operation == null || !operation.isOpen) throw DomainError.CensusOperationClosed

            val assignment = rfidTagRepository.findActiveByCode(code)
            val animal = assignment?.animalId?.let { animalRepository.getAnimal(it) }

            val (status, reason) = when {
                animal == null -> CensusRecordStatus.SURPLUS to SurplusReason.UNREGISTERED_TAG
                animal.expiredAt != null -> CensusRecordStatus.SURPLUS to SurplusReason.EXPIRED
                animal.herdId == null -> CensusRecordStatus.SURPLUS to SurplusReason.NO_HERD
                animal.herdId != operation.herdId -> CensusRecordStatus.SURPLUS to SurplusReason.OTHER_HERD
                else -> CensusRecordStatus.PRESENT to null
            }

            val recordedAt = readAt ?: System.currentTimeMillis()
            val newId = censusRepository.addRecord(
                operationId = operationId,
                rfidCode = code,
                animalId = animal?.id,
                status = status,
                surplusReason = reason,
                recordedAt = recordedAt
            )

            if (newId == null) {
                Result.success(CensusScanOutcome.Duplicate)
            } else {
                Result.success(
                    CensusScanOutcome.Added(
                        CensusRecord(
                            id = newId,
                            operationId = operationId,
                            rfidCode = code,
                            animalId = animal?.id,
                            status = status,
                            surplusReason = reason,
                            recordedAt = recordedAt,
                            tags = animal?.tags ?: AnimalTags.EMPTY
                        )
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: DomainError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(DomainError.Unknown(e))
        }
    }
}
