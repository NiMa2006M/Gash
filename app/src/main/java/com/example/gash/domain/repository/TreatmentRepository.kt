package com.example.gash.domain.repository

import com.example.gash.domain.model.AnimalTreatment
import com.example.gash.domain.model.TreatmentAnimal
import com.example.gash.domain.model.TreatmentHistoryItem
import com.example.gash.domain.model.TreatmentKind
import kotlinx.coroutines.flow.Flow

interface TreatmentRepository {
    suspend fun findActiveAnimalIdsByPlaque(code: String): List<Long>
    suspend fun getActiveAnimalIdsByHerd(herdId: Long): List<Long>

    suspend fun createOperation(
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
    ): Long

    suspend fun addRecords(operationId: Long, animals: List<Pair<Long, String?>>)
    suspend fun deleteOperation(operationId: Long)

    fun observeHistory(): Flow<List<TreatmentHistoryItem>>
    fun observeAnimalTreatments(animalId: Long): Flow<List<AnimalTreatment>>
    fun observeOperationAnimals(operationId: Long): Flow<List<TreatmentAnimal>>
}