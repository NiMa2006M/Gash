package com.example.gash.domain.repository

import com.example.gash.domain.model.DiseaseSeed
import com.example.gash.domain.model.DiseaseType
import com.example.gash.domain.model.TreatmentDetails
import com.example.gash.domain.model.TreatmentProtocol
import kotlinx.coroutines.flow.Flow

interface TreatmentCatalogRepository {
    fun observeDiseases(): Flow<List<DiseaseType>>
    suspend fun getDisease(id: Long): DiseaseType?
    suspend fun findDiseaseByName(name: String): FoundDisease?
    suspend fun addDisease(name: String): Long
    suspend fun restoreDisease(id: Long, name: String)

    fun observeProtocols(diseaseTypeId: Long): Flow<List<TreatmentProtocol>>
    suspend fun addProtocol(diseaseTypeId: Long, details: TreatmentDetails): Long
    suspend fun archiveProtocol(id: Long)

    suspend fun seedDefaultsIfEmpty(seeds: List<DiseaseSeed>): Boolean
}

data class FoundDisease(val disease: DiseaseType, val isArchived: Boolean)
