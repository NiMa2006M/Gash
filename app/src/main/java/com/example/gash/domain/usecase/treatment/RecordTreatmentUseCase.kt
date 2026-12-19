package com.example.gash.domain.usecase.treatment

import com.example.gash.domain.error.DomainError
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
        val dosage = request.dosageText?.trim()?.ifEmpty { null }
        val duration = request.durationDays?.takeIf { it > 0 }
        val notes = request.notes?.trim()?.ifEmpty { null }
        val treatmentName = request.treatmentName.trim()
        if (treatmentName.isEmpty()) return Result.failure(DomainError.EmptyTreatmentName)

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

                val operationId = treatmentRepository.createOperation(
                    kind = request.kind,
                    diseaseTypeId = disease.id,
                    diseaseName = disease.name,
                    treatmentId = request.treatmentId,
                    treatmentName = treatmentName,
                    dosageText = dosage,
                    durationDays = duration,
                    notes = notes,
                    herdId = request.herdId,
                    herdName = request.herdName
                )
                treatmentRepository.addRecords(operationId, animals)

                if (request.saveAsDefaults && request.treatmentId != null) {
                    catalogRepository.updateDefaults(request.treatmentId, dosage, duration, notes)
                }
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
}