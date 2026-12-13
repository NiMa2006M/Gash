package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.TreatmentDetails
import com.example.gash.domain.model.TreatmentKind
import com.example.gash.domain.model.TreatmentRequest
import com.example.gash.domain.model.TreatmentSaved
import com.example.gash.domain.repository.AnimalRepository
import com.example.gash.domain.repository.TreatmentCatalogRepository
import com.example.gash.domain.repository.TreatmentRepository
import com.example.gash.domain.transaction.TransactionRunner
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class RecordTreatmentUseCase @Inject constructor(
    private val treatmentRepository: TreatmentRepository,
    private val catalogRepository: TreatmentCatalogRepository,
    private val animalRepository: AnimalRepository,
    private val transactionRunner: TransactionRunner
) {
    suspend operator fun invoke(request: TreatmentRequest): Result<TreatmentSaved> {
        val details = request.details.normalized()
        if (details.name.isEmpty()) return Result.failure(DomainError.EmptyTreatmentName)

        return try {
            val saved = transactionRunner.run {
                val disease = catalogRepository.getDisease(request.diseaseTypeId)
                    ?: throw DomainError.DiseaseNotFound

                val animals: List<Pair<Long, String?>> = when (request.kind) {
                    TreatmentKind.INDIVIDUAL -> {
                        val animalId = request.animalId ?: throw DomainError.TreatmentTargetMissing
                        val animal = animalRepository.getAnimal(animalId) ?: throw DomainError.AnimalNotFound
                        if (animal.expiredAt != null) throw DomainError.AnimalExpired
                        listOf(animalId to request.plaque?.trim()?.ifEmpty { null })
                    }

                    TreatmentKind.GROUP -> {
                        val herdId = request.herdId ?: throw DomainError.TreatmentTargetMissing
                        val ids = treatmentRepository.getActiveAnimalIdsByHerd(herdId)
                        if (ids.isEmpty()) throw DomainError.HerdHasNoAnimals
                        ids.map { it to null }
                    }
                }

                val protocolId = if (request.saveAsProtocol) {
                    catalogRepository.addProtocol(disease.id, details)
                } else {
                    request.protocolId
                }

                val operationId = treatmentRepository.createOperation(
                    kind = request.kind,
                    diseaseTypeId = disease.id,
                    diseaseName = disease.name,
                    protocolId = protocolId,
                    treatmentName = details.name,
                    dosageText = details.dosageText,
                    durationDays = details.durationDays,
                    notes = details.notes,
                    herdId = request.herdId,
                    herdName = request.herdName
                )
                treatmentRepository.addRecords(operationId, animals)
                TreatmentSaved(operationId, animals.size)
            }
            Result.success(saved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: DomainError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(DomainError.Unknown(e))
        }
    }

    private fun TreatmentDetails.normalized() = TreatmentDetails(
        name = name.trim(),
        dosageText = dosageText?.trim()?.ifEmpty { null },
        durationDays = durationDays?.takeIf { it > 0 },
        notes = notes?.trim()?.ifEmpty { null }
    )
}
