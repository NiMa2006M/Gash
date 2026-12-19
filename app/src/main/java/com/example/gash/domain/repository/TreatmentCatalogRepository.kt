package com.example.gash.domain.repository

import com.example.gash.domain.model.DiseaseSeed
import com.example.gash.domain.model.DiseaseType
import com.example.gash.domain.model.Treatment
import kotlinx.coroutines.flow.Flow

interface TreatmentCatalogRepository {
    fun observeDiseases(): Flow<List<DiseaseType>>
    suspend fun getDisease(id: Long): DiseaseType?
    suspend fun findDiseaseByName(name: String): FoundDisease?
    suspend fun addDisease(name: String): Long
    suspend fun restoreDisease(id: Long, name: String)
    suspend fun archiveDisease(id: Long)
    fun observeTreatments(diseaseTypeId: Long): Flow<List<Treatment>>
    suspend fun getTreatment(id: Long): Treatment?
    suspend fun findByName(diseaseTypeId: Long, name: String): FoundTreatment?
    suspend fun add(diseaseTypeId: Long, name: String): Long
    suspend fun restore(id: Long, name: String)
    suspend fun updateDefaults(id: Long, dosageText: String?, durationDays: Int?, notes: String?)
    suspend fun archive(id: Long)
    suspend fun seedDefaultsIfEmpty(seeds: List<DiseaseSeed>): Boolean
}

data class FoundDisease(val disease: DiseaseType, val isArchived: Boolean)

data class FoundTreatment(val treatment: Treatment, val isArchived: Boolean)