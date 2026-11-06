package com.example.gash.domain.usecase.census

import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.CensusRecordStatus
import com.example.gash.domain.repository.AnimalRepository
import com.example.gash.domain.repository.CensusRepository
import com.example.gash.domain.transaction.TransactionRunner
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class FinishCensusOperationUseCase @Inject constructor(
    private val censusRepository: CensusRepository,
    private val animalRepository: AnimalRepository,
    private val transactionRunner: TransactionRunner
) {
    suspend operator fun invoke(operationId: Long): Result<Unit> {
        return try {
            transactionRunner.run {
                val operation = censusRepository.getOperation(operationId)
                if (operation == null || !operation.isOpen) throw DomainError.CensusOperationClosed

                if (censusRepository.countScans(operationId) == 0) {
                    censusRepository.deleteOperation(operationId)
                    return@run
                }

                val expected = operation.herdId
                    ?.let { animalRepository.observeAnimalsByHerd(it).first() }
                    .orEmpty()
                    .filter { it.expiredAt == null && !it.activeRfidCode.isNullOrBlank() }

                val presentAnimalIds = censusRepository.getRecords(operationId)
                    .filter { it.status == CensusRecordStatus.PRESENT }
                    .mapNotNull { it.animalId }
                    .toSet()

                expected.filter { it.id !in presentAnimalIds }.forEach { animal ->
                    censusRepository.addRecord(
                        operationId = operationId,
                        rfidCode = animal.activeRfidCode.orEmpty(),
                        animalId = animal.id,
                        status = CensusRecordStatus.ABSENT,
                        surplusReason = null,
                        recordedAt = System.currentTimeMillis()
                    )
                }

                censusRepository.finishOperation(operationId, expectedCount = expected.size)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: DomainError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(DomainError.Unknown(e))
        }
    }
}
