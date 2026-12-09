package com.example.gash.domain.repository

import com.example.gash.domain.model.CensusMode
import com.example.gash.domain.model.CensusOperation
import com.example.gash.domain.model.CensusOperationSummary
import com.example.gash.domain.model.CensusRecord
import com.example.gash.domain.model.CensusRecordStatus
import com.example.gash.domain.model.Herd
import com.example.gash.domain.model.SurplusReason
import kotlinx.coroutines.flow.Flow

interface CensusRepository {
    suspend fun getOpenOperation(): CensusOperation?
    suspend fun getOperation(operationId: Long): CensusOperation?
    suspend fun createOperation(herd: Herd, mode: CensusMode): Long
    suspend fun finishOperation(operationId: Long, expectedCount: Int)
    suspend fun deleteOperation(operationId: Long)

    suspend fun markDeviceStarted(operationId: Long)
    suspend fun markDeviceStopped(operationId: Long)

    fun observeRecords(operationId: Long): Flow<List<CensusRecord>>
    suspend fun getRecords(operationId: Long): List<CensusRecord>
    suspend fun countScans(operationId: Long): Int
    fun observeFinishedOperationSummaries(): Flow<List<CensusOperationSummary>>

    suspend fun addRecord(
        operationId: Long,
        rfidCode: String,
        animalId: Long?,
        status: CensusRecordStatus,
        surplusReason: SurplusReason?,
        recordedAt: Long
    ): Long?
}
