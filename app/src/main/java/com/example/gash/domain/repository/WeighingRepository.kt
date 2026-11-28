package com.example.gash.domain.repository

import com.example.gash.domain.model.Herd
import com.example.gash.domain.model.WeighingRecord
import com.example.gash.domain.model.WeighingSession
import com.example.gash.domain.model.WeighingSessionSummary
import com.example.gash.domain.model.WeightRecord
import kotlinx.coroutines.flow.Flow

interface WeighingRepository {
    suspend fun getOpenSession(): WeighingSession?
    suspend fun getSession(sessionId: Long): WeighingSession?
    suspend fun createSession(herd: Herd): Long
    suspend fun createImportedSession(herd: Herd, at: Long): Long
    suspend fun finishSession(sessionId: Long)
    suspend fun deleteSession(sessionId: Long)
    suspend fun countRecords(sessionId: Long): Int

    fun observeRecords(sessionId: Long): Flow<List<WeighingRecord>>
    fun observeSessionSummaries(): Flow<List<WeighingSessionSummary>>

    suspend fun findSessionRecord(sessionId: Long, animalId: Long): WeightRecord?
    suspend fun addRecord(sessionId: Long, animalId: Long, weightKg: Double, recordedAt: Long): Long
    suspend fun replaceRecord(recordId: Long, weightKg: Double, recordedAt: Long)
}
