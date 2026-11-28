package com.example.gash.data.repository

import com.example.gash.core.database.dao.WeighingDao
import com.example.gash.core.database.entity.WeighingSessionEntity
import com.example.gash.core.database.entity.WeightRecordEntity
import com.example.gash.data.mapper.toDomain
import com.example.gash.domain.model.Herd
import com.example.gash.domain.model.WeighingRecord
import com.example.gash.domain.model.WeighingSession
import com.example.gash.domain.model.WeighingSessionSummary
import com.example.gash.domain.model.WeightRecord
import com.example.gash.domain.repository.WeighingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class WeighingRepositoryImpl @Inject constructor(
    private val dao: WeighingDao
) : WeighingRepository {

    override suspend fun getOpenSession(): WeighingSession? = dao.getOpenSession()?.toDomain()

    override suspend fun getSession(sessionId: Long): WeighingSession? = dao.getSession(sessionId)?.toDomain()

    override suspend fun createSession(herd: Herd): Long =
        dao.insertSession(
            WeighingSessionEntity(
                herdId = herd.id,
                herdNameSnapshot = herd.name,
                startedAt = System.currentTimeMillis()
            )
        )

    override suspend fun createImportedSession(herd: Herd, at: Long): Long =
        dao.insertSession(
            WeighingSessionEntity(
                herdId = herd.id,
                herdNameSnapshot = herd.name,
                startedAt = at,
                finishedAt = at
            )
        )

    override suspend fun finishSession(sessionId: Long) =
        dao.finishSession(sessionId, System.currentTimeMillis())

    override suspend fun deleteSession(sessionId: Long) = dao.deleteSession(sessionId)

    override suspend fun countRecords(sessionId: Long): Int = dao.countRecords(sessionId)

    override fun observeRecords(sessionId: Long): Flow<List<WeighingRecord>> =
        dao.observeSessionRecords(sessionId).map { rows -> rows.map { it.toDomain() } }

    override fun observeSessionSummaries(): Flow<List<WeighingSessionSummary>> =
        dao.observeSessionSummaries().map { rows -> rows.map { it.toDomain() } }

    override suspend fun findSessionRecord(sessionId: Long, animalId: Long): WeightRecord? =
        dao.getSessionRecord(sessionId, animalId)?.toDomain()

    override suspend fun addRecord(sessionId: Long, animalId: Long, weightKg: Double, recordedAt: Long): Long =
        dao.insertRecord(
            WeightRecordEntity(
                animalId = animalId,
                weightKg = weightKg,
                recordedAt = recordedAt,
                sessionId = sessionId
            )
        )

    override suspend fun replaceRecord(recordId: Long, weightKg: Double, recordedAt: Long) =
        dao.updateRecord(recordId, weightKg, recordedAt)
}
