package com.example.gash.core.database.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.gash.core.database.entity.CensusOperationEntity
import com.example.gash.core.database.entity.CensusRecordEntity
import kotlinx.coroutines.flow.Flow

data class CensusRecordRow(
    @Embedded val record: CensusRecordEntity,
    val tag1: String?,
    val tag2: String?,
    val tag3: String?
)

data class CensusOperationSummaryRow(
    val id: Long,
    val herdName: String,
    val startedAt: Long,
    val finishedAt: Long?,
    val presentCount: Int,
    val absentCount: Int,
    val surplusCount: Int
)

@Dao
interface CensusDao {

    @Insert
    suspend fun insertOperation(operation: CensusOperationEntity): Long

    @Query("SELECT * FROM census_operations WHERE finishedAt IS NULL ORDER BY id DESC LIMIT 1")
    suspend fun getOpenOperation(): CensusOperationEntity?

    @Query("SELECT * FROM census_operations WHERE id = :operationId")
    suspend fun getOperation(operationId: Long): CensusOperationEntity?

    @Query("UPDATE census_operations SET finishedAt = :finishedAt, expectedCount = :expectedCount WHERE id = :operationId")
    suspend fun finishOperation(operationId: Long, finishedAt: Long, expectedCount: Int)

    @Query("UPDATE census_operations SET deviceStartedAt = :at WHERE id = :operationId")
    suspend fun markDeviceStarted(operationId: Long, at: Long)

    @Query("UPDATE census_operations SET deviceStoppedAt = :at WHERE id = :operationId")
    suspend fun markDeviceStopped(operationId: Long, at: Long)

    @Query("DELETE FROM census_operations WHERE id = :operationId")
    suspend fun deleteOperation(operationId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRecord(record: CensusRecordEntity): Long

    @Query("SELECT COUNT(*) FROM census_records WHERE operationId = :operationId AND status != 'ABSENT'")
    suspend fun countScans(operationId: Long): Int

    @Query("SELECT * FROM census_records WHERE operationId = :operationId")
    suspend fun getRecords(operationId: Long): List<CensusRecordEntity>

    @Query(
        """
        SELECT r.*, a.tag1 AS tag1, a.tag2 AS tag2, a.tag3 AS tag3
        FROM census_records r
        LEFT JOIN animals a ON a.id = r.animalId
        WHERE r.operationId = :operationId
        ORDER BY r.recordedAt DESC, r.id DESC
        """
    )
    fun observeRecords(operationId: Long): Flow<List<CensusRecordRow>>

    @Query(
        """
        SELECT op.id AS id, op.herdNameSnapshot AS herdName, op.startedAt AS startedAt,
               op.finishedAt AS finishedAt,
               (SELECT COUNT(*) FROM census_records r WHERE r.operationId = op.id AND r.status = 'PRESENT') AS presentCount,
               (SELECT COUNT(*) FROM census_records r WHERE r.operationId = op.id AND r.status = 'ABSENT') AS absentCount,
               (SELECT COUNT(*) FROM census_records r WHERE r.operationId = op.id AND r.status = 'SURPLUS') AS surplusCount
        FROM census_operations op
        WHERE op.finishedAt IS NOT NULL
        ORDER BY op.id DESC
        """
    )
    fun observeFinishedOperationSummaries(): Flow<List<CensusOperationSummaryRow>>
}
