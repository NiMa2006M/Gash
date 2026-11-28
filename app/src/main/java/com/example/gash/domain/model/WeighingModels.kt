package com.example.gash.domain.model

data class WeighingSession(
    val id: Long,
    val herdId: Long?,
    val herdName: String,
    val startedAt: Long,
    val finishedAt: Long?
) {
    val isOpen: Boolean get() = finishedAt == null

    val isImported: Boolean get() = finishedAt != null && finishedAt == startedAt
}

data class WeighingSessionSummary(
    val id: Long,
    val herdName: String,
    val startedAt: Long,
    val finishedAt: Long?,
    val recordCount: Int,
    val totalWeightKg: Double
) {
    val isOpen: Boolean get() = finishedAt == null
}

data class WeighingRecord(
    val id: Long,
    val sessionId: Long?,
    val animalId: Long,
    val animalHerdId: Long?,
    val weightKg: Double,
    val recordedAt: Long,
    val rfidCode: String?,
    val tags: AnimalTags
)

enum class HerdMatch { IN_HERD, OTHER_HERD, NO_HERD }

sealed interface WeighingIdentity {
    data class Known(
        val animal: Animal,
        val herdMatch: HerdMatch,
        val previousWeightKg: Double?,
        val previousWeightRecordedAt: Long?,
        val rfidCode: String?
    ) : WeighingIdentity

    data class UnknownTag(val code: String) : WeighingIdentity

    data class Expired(val animal: Animal) : WeighingIdentity
}

enum class DuplicatePolicy { ASK, ADD_NEW, REPLACE }

sealed interface WeighingRecordOutcome {
    data class Recorded(val recordId: Long, val weightKg: Double) : WeighingRecordOutcome
    data class AlreadyWeighed(val existing: WeightRecord, val newWeightKg: Double) : WeighingRecordOutcome
}
