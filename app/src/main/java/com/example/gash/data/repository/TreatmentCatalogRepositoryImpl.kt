package com.example.gash.data.repository

import androidx.room.withTransaction
import com.example.gash.core.database.AppDatabase
import com.example.gash.core.database.dao.TreatmentCatalogDao
import com.example.gash.core.database.entity.DiseaseTypeEntity
import com.example.gash.core.database.entity.TreatmentEntity
import com.example.gash.data.mapper.toDomain
import com.example.gash.domain.model.DiseaseSeed
import com.example.gash.domain.model.DiseaseType
import com.example.gash.domain.model.Treatment
import com.example.gash.domain.repository.FoundDisease
import com.example.gash.domain.repository.FoundTreatment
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
    override suspend fun archiveDisease(id: Long) = dao.archiveDisease(id)

    override fun observeTreatments(diseaseTypeId: Long): Flow<List<Treatment>> =
        dao.observeTreatmentsForDisease(diseaseTypeId).map { list -> list.map { it.toDomain() } }

    override suspend fun getTreatment(id: Long): Treatment? = dao.getTreatmentById(id)?.toDomain()

    override suspend fun findByName(diseaseTypeId: Long, name: String): FoundTreatment? =
        dao.getTreatmentByNormalizedName(diseaseTypeId, name.normalizedForSearch())?.let {
            FoundTreatment(it.toDomain(), it.isArchived)
        }

    override suspend fun add(diseaseTypeId: Long, name: String): Long =
        dao.insertTreatment(newEntity(diseaseTypeId, name))

    override suspend fun restore(id: Long, name: String) {
        val entity = dao.getTreatmentById(id) ?: return
        dao.updateTreatment(entity.copy(name = name, normalizedName = name.normalizedForSearch(), isArchived = false))
    }

    override suspend fun updateDefaults(id: Long, dosageText: String?, durationDays: Int?, notes: String?) {
        val entity = dao.getTreatmentById(id) ?: return
        dao.updateTreatment(entity.copy(dosageText = dosageText, durationDays = durationDays, notes = notes))
    }

    override suspend fun archive(id: Long) = dao.archiveTreatment(id)

    override suspend fun seedDefaultsIfEmpty(seeds: List<DiseaseSeed>): Boolean =
        database.withTransaction {
            if (dao.countDiseases() > 0) return@withTransaction false
            val now = System.currentTimeMillis()
            seeds.forEach { seed ->
                val diseaseId = dao.insertDisease(newDisease(seed.name, now))
                seed.treatments.forEach { t ->
                    dao.insertTreatment(
                        TreatmentEntity(
                            diseaseTypeId = diseaseId,
                            name = t.name,
                            normalizedName = t.name.normalizedForSearch(),
                            dosageText = t.dosageText,
                            durationDays = t.durationDays,
                            notes = t.notes,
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

    private fun newEntity(diseaseTypeId: Long, name: String, now: Long = System.currentTimeMillis()) = TreatmentEntity(
        diseaseTypeId = diseaseTypeId,
        name = name,
        normalizedName = name.normalizedForSearch(),
        dosageText = null,
        durationDays = null,
        notes = null,
        createdAt = now
    )
}