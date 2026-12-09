package com.example.gash.data.mapper

import com.example.gash.core.database.dao.CensusOperationSummaryRow
import com.example.gash.core.database.dao.CensusRecordRow
import com.example.gash.core.database.entity.CensusOperationEntity
import com.example.gash.core.database.entity.CensusRecordEntity
import com.example.gash.domain.model.AnimalTags
import com.example.gash.domain.model.CensusMode
import com.example.gash.domain.model.CensusOperation
import com.example.gash.domain.model.CensusOperationSummary
import com.example.gash.domain.model.CensusRecord
import com.example.gash.domain.model.CensusRecordStatus
import com.example.gash.domain.model.SurplusReason

fun CensusOperationEntity.toDomain(): CensusOperation = CensusOperation(
    id = id,
    herdId = herdId,
    herdName = herdNameSnapshot,
    startedAt = startedAt,
    finishedAt = finishedAt,
    expectedCount = expectedCount,
    mode = runCatching { CensusMode.valueOf(mode) }.getOrDefault(CensusMode.NEW),
    deviceStartedAt = deviceStartedAt,
    deviceStoppedAt = deviceStoppedAt
)

fun CensusRecordEntity.toDomain(tags: AnimalTags = AnimalTags.EMPTY): CensusRecord = CensusRecord(
    id = id,
    operationId = operationId,
    rfidCode = rfidCode,
    animalId = animalId,
    status = runCatching { CensusRecordStatus.valueOf(status) }.getOrDefault(CensusRecordStatus.SURPLUS),
    surplusReason = surplusReason?.let { runCatching { SurplusReason.valueOf(it) }.getOrNull() },
    recordedAt = recordedAt,
    tags = tags
)

fun CensusRecordRow.toDomain(): CensusRecord =
    record.toDomain(AnimalTags(tag1, tag2, tag3))

fun CensusOperationSummaryRow.toDomain(): CensusOperationSummary = CensusOperationSummary(
    id = id,
    herdName = herdName,
    startedAt = startedAt,
    finishedAt = finishedAt,
    presentCount = presentCount,
    absentCount = absentCount,
    surplusCount = surplusCount
)
