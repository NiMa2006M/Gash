package com.example.gash.data.repository

import androidx.room.withTransaction
import com.example.gash.core.database.AppDatabase
import com.example.gash.core.database.dao.TreatmentCatalogDao
import com.example.gash.core.database.entity.DiseaseTypeEntity
import com.example.gash.core.database.entity.TreatmentProtocolEntity
import com.example.gash.data.mapper.toDomain
import com.example.gash.domain.model.DiseaseSeed
import com.example.gash.domain.model.DiseaseType
import com.example.gash.domain.model.TreatmentDetails
import com.example.gash.domain.model.TreatmentProtocol
import com.example.gash.domain.repository.FoundDisease
import com.example.gash.domain.repository.TreatmentCatalogRepository
import com.example.gash.ui.helper.normalizedForSearch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TreatmentCatalogRepositoryImpl @Inject constructor(
    private val database: AppDatabase,
    private val dao: TreatmentCatalogDao
) : TreatmentCatalogRepository {

    override fun observeDiseases(): Flow<List<DiseaseType>> =
        dao.observeActiveDiseases().map { list -> list.map { it.toDomain() } }

    override suspend fun getDisease(id: Long): DiseaseType? = dao.getDiseaseById(id)?.toDomain()

    override suspend fun findDiseaseByName(name: String): FoundDisease? =
        dao.getDiseaseByNormalizedName(name.normalizedForSearch())?.let {
            FoundDisease(it.toDomain(), it.isArchived)
        }

    override suspend fun addDisease(name: String): Long = dao.insertDisease(newDisease(name))

    override suspend fun restoreDisease(id: Long, name: String) {
        val entity = dao.getDiseaseById(id) ?: return
        dao.updateDisease(
            entity.copy(name = name, normalizedName = name.normalizedForSearch(), isArchived = false)
        )
    }

    override fun observeProtocols(diseaseTypeId: Long): Flow<List<TreatmentProtocol>> =
        dao.observeProtocols(diseaseTypeId).map { list -> list.map { it.toDomain() } }

    override suspend fun addProtocol(diseaseTypeId: Long, details: TreatmentDetails): Long =
        dao.insertProtocol(
            TreatmentProtocolEntity(
                diseaseTypeId = diseaseTypeId,
                name = details.name,
                dosageText = details.dosageText,
                durationDays = details.durationDays,
                notes = details.notes,
                createdAt = System.currentTimeMillis()
            )
        )

    override suspend fun archiveProtocol(id: Long) = dao.archiveProtocol(id)

    override suspend fun seedDefaultsIfEmpty(seeds: List<DiseaseSeed>): Boolean =
        database.withTransaction {
            if (dao.countDiseases() > 0) return@withTransaction false
            val now = System.currentTimeMillis()
            seeds.forEach { seed ->
                val diseaseId = dao.insertDisease(newDisease(seed.name, now))
                seed.protocols.forEach { p ->
                    dao.insertProtocol(
                        TreatmentProtocolEntity(
                            diseaseTypeId = diseaseId,
                            name = p.name,
                            dosageText = p.dosageText,
                            durationDays = p.durationDays,
                            notes = p.notes,
                            createdAt = now
                        )
                    )
                }
            }
            true
        }

    private fun newDisease(name: String, now: Long = System.currentTimeMillis()) = DiseaseTypeEntity(
        name = name,
        normalizedName = name.normalizedForSearch(),
        createdAt = now
    )
}
