package com.example.gash.data.repository

import com.example.gash.core.database.dao.CensusDao
import com.example.gash.core.database.entity.CensusOperationEntity
import com.example.gash.core.database.entity.CensusRecordEntity
import com.example.gash.data.mapper.toDomain
import com.example.gash.domain.model.CensusMode
import com.example.gash.domain.model.CensusOperation
import com.example.gash.domain.model.CensusOperationSummary
import com.example.gash.domain.model.CensusRecord
import com.example.gash.domain.model.CensusRecordStatus
import com.example.gash.domain.model.Herd
import com.example.gash.domain.model.SurplusReason
import com.example.gash.domain.repository.CensusRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CensusRepositoryImpl @Inject constructor(
    private val dao: CensusDao
) : CensusRepository {

    override suspend fun getOpenOperation(): CensusOperation? = dao.getOpenOperation()?.toDomain()

    override suspend fun getOperation(operationId: Long): CensusOperation? =
        dao.getOperation(operationId)?.toDomain()

    override suspend fun createOperation(herd: Herd, mode: CensusMode): Long =
        dao.insertOperation(
            CensusOperationEntity(
                herdId = herd.id,
                herdNameSnapshot = herd.name,
                startedAt = System.currentTimeMillis(),
                mode = mode.name
            )
        )

    override suspend fun finishOperation(operationId: Long, expectedCount: Int) =
        dao.finishOperation(operationId, System.currentTimeMillis(), expectedCount)

    override suspend fun deleteOperation(operationId: Long) = dao.deleteOperation(operationId)

    override suspend fun markDeviceStarted(operationId: Long) =
        dao.markDeviceStarted(operationId, System.currentTimeMillis())

    override suspend fun markDeviceStopped(operationId: Long) =
        dao.markDeviceStopped(operationId, System.currentTimeMillis())

    override fun observeRecords(operationId: Long): Flow<List<CensusRecord>> =
        dao.observeRecords(operationId).map { rows -> rows.map { it.toDomain() } }

    override suspend fun getRecords(operationId: Long): List<CensusRecord> =
        dao.getRecords(operationId).map { it.toDomain() }

    override suspend fun countScans(operationId: Long): Int = dao.countScans(operationId)

    override fun observeFinishedOperationSummaries(): Flow<List<CensusOperationSummary>> =
        dao.observeFinishedOperationSummaries().map { rows -> rows.map { it.toDomain() } }

    override suspend fun addRecord(
        operationId: Long,
        rfidCode: String,
        animalId: Long?,
        status: CensusRecordStatus,
        surplusReason: SurplusReason?,
        recordedAt: Long
    ): Long? {
        val id = dao.insertRecord(
            CensusRecordEntity(
                operationId = operationId,
                rfidCode = rfidCode,
                animalId = animalId,
                status = status.name,
                surplusReason = surplusReason?.name,
                recordedAt = recordedAt
            )
        )
        return id.takeIf { it != -1L }
    }
}
