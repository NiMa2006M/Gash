package com.example.gash.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.gash.core.database.entity.TreatmentOperationEntity
import com.example.gash.core.database.entity.TreatmentRecordEntity
import kotlinx.coroutines.flow.Flow

data class TreatmentHistoryRow(
    val id: Long,
    val kind: String,
    val diseaseName: String,
    val treatmentName: String,
    val dosageText: String?,
    val durationDays: Int?,
    val notes: String?,
    val herdName: String?,
    val treatedAt: Long,
    val animalCount: Int,
    val firstAnimalId: Long?,
    val firstPlaque: String?
)

data class AnimalTreatmentRow(
    val recordId: Long,
    val operationId: Long,
    val kind: String,
    val diseaseName: String,
    val treatmentName: String,
    val dosageText: String?,
    val durationDays: Int?,
    val notes: String?,
    val herdName: String?,
    val treatedAt: Long
)

data class TreatmentAnimalRow(
    val animalId: Long,
    val plaque: String?,
    val rfidCode: String?
)

@Dao
interface TreatmentDao {

    @Insert
    suspend fun insertOperation(operation: TreatmentOperationEntity): Long

    @Insert
    suspend fun insertRecords(records: List<TreatmentRecordEntity>)

    @Query("DELETE FROM treatment_operations WHERE id = :operationId")
    suspend fun deleteOperation(operationId: Long)

    @Query(
        """
        SELECT op.id AS id, op.kind AS kind, op.diseaseName AS diseaseName,
               op.treatmentName AS treatmentName, op.dosageText AS dosageText,
               op.durationDays AS durationDays, op.notes AS notes,
               op.herdNameSnapshot AS herdName, op.treatedAt AS treatedAt,
               (SELECT COUNT(*) FROM treatment_records r WHERE r.operationId = op.id) AS animalCount,
               (SELECT r.animalId FROM treatment_records r WHERE r.operationId = op.id ORDER BY r.id LIMIT 1) AS firstAnimalId,
               (SELECT r.plaque FROM treatment_records r WHERE r.operationId = op.id ORDER BY r.id LIMIT 1) AS firstPlaque
        FROM treatment_operations op
        ORDER BY op.treatedAt DESC, op.id DESC
        """
    )
    fun observeHistory(): Flow<List<TreatmentHistoryRow>>

    @Query(
        """
        SELECT r.id AS recordId, op.id AS operationId, op.kind AS kind,
               op.diseaseName AS diseaseName, op.treatmentName AS treatmentName,
               op.dosageText AS dosageText, op.durationDays AS durationDays, op.notes AS notes,
               op.herdNameSnapshot AS herdName, op.treatedAt AS treatedAt
        FROM treatment_records r
        INNER JOIN treatment_operations op ON op.id = r.operationId
        WHERE r.animalId = :animalId
        ORDER BY op.treatedAt DESC, r.id DESC
        """
    )
    fun observeAnimalTreatments(animalId: Long): Flow<List<AnimalTreatmentRow>>

    @Query(
        """
        SELECT DISTINCT a.id FROM animals a
        LEFT JOIN rfid_tags t ON t.animalId = a.id AND t.isActive = 1
        WHERE a.expiredAt IS NULL AND (
            t.code = :code COLLATE NOCASE OR
            a.tag1 = :code COLLATE NOCASE OR
            a.tag2 = :code COLLATE NOCASE OR
            a.tag3 = :code COLLATE NOCASE
        )
        """
    )
    suspend fun findActiveAnimalIdsByPlaque(code: String): List<Long>

    @Query("SELECT id FROM animals WHERE herdId = :herdId AND expiredAt IS NULL ORDER BY id")
    suspend fun getActiveAnimalIdsByHerd(herdId: Long): List<Long>

    @Query(
        """
        SELECT r.animalId AS animalId, r.plaque AS plaque,
               (SELECT t.code FROM rfid_tags t WHERE t.animalId = r.animalId AND t.isActive = 1 LIMIT 1) AS rfidCode
        FROM treatment_records r
        WHERE r.operationId = :operationId
        ORDER BY r.id
        """
    )
    fun observeOperationAnimals(operationId: Long): Flow<List<TreatmentAnimalRow>>
}