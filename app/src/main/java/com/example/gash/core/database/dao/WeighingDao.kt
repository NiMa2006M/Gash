package com.example.gash.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.gash.core.database.entity.WeighingSessionEntity
import com.example.gash.core.database.entity.WeightRecordEntity
import kotlinx.coroutines.flow.Flow

data class WeighingRecordRow(
    val id: Long,
    val sessionId: Long?,
    val animalId: Long,
    val animalHerdId: Long?,
    val weightKg: Double,
    val recordedAt: Long,
    val rfidCode: String?,
    val tag1: String?,
    val tag2: String?,
    val tag3: String?
)

data class WeighingSessionSummaryRow(
    val id: Long,
    val herdName: String,
    val startedAt: Long,
    val finishedAt: Long?,
    val recordCount: Int,
    val totalWeightKg: Double?
)

@Dao
interface WeighingDao {

    @Insert
    suspend fun insertSession(session: WeighingSessionEntity): Long

    @Query("SELECT * FROM weighing_sessions WHERE finishedAt IS NULL ORDER BY id DESC LIMIT 1")
    suspend fun getOpenSession(): WeighingSessionEntity?

    @Query("SELECT * FROM weighing_sessions WHERE id = :sessionId")
    suspend fun getSession(sessionId: Long): WeighingSessionEntity?

    @Query("UPDATE weighing_sessions SET finishedAt = :finishedAt WHERE id = :sessionId")
    suspend fun finishSession(sessionId: Long, finishedAt: Long)

    @Query("DELETE FROM weighing_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Query("SELECT COUNT(*) FROM weight_records WHERE sessionId = :sessionId")
    suspend fun countRecords(sessionId: Long): Int

    @Insert
    suspend fun insertRecord(record: WeightRecordEntity): Long

    @Query(
        """
        SELECT * FROM weight_records
        WHERE sessionId = :sessionId AND animalId = :animalId
        ORDER BY id DESC LIMIT 1
        """
    )
    suspend fun getSessionRecord(sessionId: Long, animalId: Long): WeightRecordEntity?

    @Query("UPDATE weight_records SET weightKg = :weightKg, recordedAt = :recordedAt WHERE id = :recordId")
    suspend fun updateRecord(recordId: Long, weightKg: Double, recordedAt: Long)

    @Query(
        """
        SELECT w.id AS id, w.sessionId AS sessionId, w.animalId AS animalId, a.herdId AS animalHerdId,
               w.weightKg AS weightKg, w.recordedAt AS recordedAt,
               r.code AS rfidCode, a.tag1 AS tag1, a.tag2 AS tag2, a.tag3 AS tag3
        FROM weight_records w
        INNER JOIN animals a ON a.id = w.animalId
        LEFT JOIN rfid_tags r ON r.animalId = a.id AND r.isActive = 1
        WHERE w.sessionId = :sessionId
        ORDER BY w.recordedAt DESC, w.id DESC
        """
    )
    fun observeSessionRecords(sessionId: Long): Flow<List<WeighingRecordRow>>

    @Query(
        """
        SELECT s.id AS id, s.herdNameSnapshot AS herdName, s.startedAt AS startedAt,
               s.finishedAt AS finishedAt, COUNT(w.id) AS recordCount, SUM(w.weightKg) AS totalWeightKg
        FROM weighing_sessions s
        LEFT JOIN weight_records w ON w.sessionId = s.id
        GROUP BY s.id
        ORDER BY s.id DESC
        """
    )
    fun observeSessionSummaries(): Flow<List<WeighingSessionSummaryRow>>
}
