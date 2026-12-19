package com.example.gash.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.gash.core.database.entity.DiseaseTypeEntity
import com.example.gash.core.database.entity.TreatmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TreatmentCatalogDao {

    @Query("SELECT * FROM disease_types WHERE isArchived = 0 ORDER BY name COLLATE NOCASE ASC")
    fun observeActiveDiseases(): Flow<List<DiseaseTypeEntity>>

    @Query("SELECT * FROM disease_types WHERE id = :id")
    suspend fun getDiseaseById(id: Long): DiseaseTypeEntity?

    @Query("SELECT * FROM disease_types WHERE normalizedName = :normalizedName LIMIT 1")
    suspend fun getDiseaseByNormalizedName(normalizedName: String): DiseaseTypeEntity?

    @Query("SELECT COUNT(*) FROM disease_types")
    suspend fun countDiseases(): Int

    @Insert
    suspend fun insertDisease(entity: DiseaseTypeEntity): Long

    @Update
    suspend fun updateDisease(entity: DiseaseTypeEntity)

    @Query(
        """
        SELECT * FROM treatments
        WHERE diseaseTypeId = :diseaseTypeId AND isArchived = 0
        ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun observeTreatmentsForDisease(diseaseTypeId: Long): Flow<List<TreatmentEntity>>

    @Query("SELECT * FROM treatments WHERE id = :id")
    suspend fun getTreatmentById(id: Long): TreatmentEntity?

    @Query(
        """
        SELECT * FROM treatments
        WHERE diseaseTypeId = :diseaseTypeId AND normalizedName = :normalizedName LIMIT 1
        """
    )
    suspend fun getTreatmentByNormalizedName(diseaseTypeId: Long, normalizedName: String): TreatmentEntity?

    @Insert
    suspend fun insertTreatment(entity: TreatmentEntity): Long

    @Update
    suspend fun updateTreatment(entity: TreatmentEntity)

    @Query("UPDATE treatments SET isArchived = 1 WHERE id = :id")
    suspend fun archiveTreatment(id: Long)

    @Query("UPDATE disease_types SET isArchived = 1 WHERE id = :id")
    suspend fun archiveDisease(id: Long)
}