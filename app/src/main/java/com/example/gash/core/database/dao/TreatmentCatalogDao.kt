package com.example.gash.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.gash.core.database.entity.DiseaseTypeEntity
import com.example.gash.core.database.entity.TreatmentProtocolEntity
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
        SELECT * FROM treatment_protocols
        WHERE diseaseTypeId = :diseaseTypeId AND isArchived = 0
        ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun observeProtocols(diseaseTypeId: Long): Flow<List<TreatmentProtocolEntity>>

    @Query("SELECT * FROM treatment_protocols WHERE id = :id")
    suspend fun getProtocolById(id: Long): TreatmentProtocolEntity?

    @Insert
    suspend fun insertProtocol(entity: TreatmentProtocolEntity): Long

    @Query("UPDATE treatment_protocols SET isArchived = 1 WHERE id = :id")
    suspend fun archiveProtocol(id: Long)
}
