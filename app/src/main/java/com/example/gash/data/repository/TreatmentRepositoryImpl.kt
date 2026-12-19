package com.example.gash.data.repository

import com.example.gash.core.database.dao.TreatmentDao
import com.example.gash.core.database.entity.TreatmentOperationEntity
import com.example.gash.core.database.entity.TreatmentRecordEntity
import com.example.gash.data.mapper.toDomain
import com.example.gash.domain.model.AnimalTreatment
import com.example.gash.domain.model.TreatmentAnimal
import com.example.gash.domain.model.TreatmentHistoryItem
import com.example.gash.domain.model.TreatmentKind
import com.example.gash.domain.repository.TreatmentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TreatmentRepositoryImpl @Inject constructor(
    private val dao: TreatmentDao
) : TreatmentRepository {

    override suspend fun findActiveAnimalIdsByPlaque(code: String): List<Long> =
        dao.findActiveAnimalIdsByPlaque(code)

    override suspend fun getActiveAnimalIdsByHerd(herdId: Long): List<Long> =
        dao.getActiveAnimalIdsByHerd(herdId)

    override suspend fun createOperation(
        kind: TreatmentKind,
        diseaseTypeId: Long,
        diseaseName: String,
        treatmentId: Long?,
        treatmentName: String,
        dosageText: String?,
        durationDays: Int?,
        notes: String?,
        herdId: Long?,
        herdName: String?
    ): Long = dao.insertOperation(
        TreatmentOperationEntity(
            kind = kind.name,
            diseaseTypeId = diseaseTypeId,
            diseaseName = diseaseName,
            treatmentId = treatmentId,
            treatmentName = treatmentName,
            dosageText = dosageText,
            durationDays = durationDays,
            notes = notes,
            herdId = herdId,
            herdNameSnapshot = herdName,
            treatedAt = System.currentTimeMillis()
        )
    )

    override suspend fun addRecords(operationId: Long, animals: List<Pair<Long, String?>>) {
        val now = System.currentTimeMillis()
        dao.insertRecords(
            animals.map { (animalId, plaque) ->
                TreatmentRecordEntity(
                    operationId = operationId,
                    animalId = animalId,
                    plaque = plaque,
                    recordedAt = now
                )
            }
        )
    }

    override suspend fun deleteOperation(operationId: Long) = dao.deleteOperation(operationId)

    override fun observeHistory(): Flow<List<TreatmentHistoryItem>> =
        dao.observeHistory().map { list -> list.map { it.toDomain() } }

    override fun observeAnimalTreatments(animalId: Long): Flow<List<AnimalTreatment>> =
        dao.observeAnimalTreatments(animalId).map { list -> list.map { it.toDomain() } }

    override fun observeOperationAnimals(operationId: Long): Flow<List<TreatmentAnimal>> =
        dao.observeOperationAnimals(operationId).map { list -> list.map { it.toDomain() } }
}