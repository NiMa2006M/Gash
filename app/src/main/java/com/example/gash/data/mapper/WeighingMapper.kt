package com.example.gash.data.mapper

import com.example.gash.core.database.dao.WeighingRecordRow
import com.example.gash.core.database.dao.WeighingSessionSummaryRow
import com.example.gash.core.database.entity.WeighingSessionEntity
import com.example.gash.domain.model.AnimalTags
import com.example.gash.domain.model.WeighingRecord
import com.example.gash.domain.model.WeighingSession
import com.example.gash.domain.model.WeighingSessionSummary

fun WeighingSessionEntity.toDomain(): WeighingSession = WeighingSession(
    id = id,
    herdId = herdId,
    herdName = herdNameSnapshot,
    startedAt = startedAt,
    finishedAt = finishedAt
)

fun WeighingRecordRow.toDomain(): WeighingRecord = WeighingRecord(
    id = id,
    sessionId = sessionId,
    animalId = animalId,
    animalHerdId = animalHerdId,
    weightKg = weightKg,
    recordedAt = recordedAt,
    rfidCode = rfidCode,
    tags = AnimalTags(tag1, tag2, tag3)
)

fun WeighingSessionSummaryRow.toDomain(): WeighingSessionSummary = WeighingSessionSummary(
    id = id,
    herdName = herdName,
    startedAt = startedAt,
    finishedAt = finishedAt,
    recordCount = recordCount,
    totalWeightKg = totalWeightKg ?: 0.0
)
