package com.example.gash.domain.model

enum class CensusRecordStatus { PRESENT, SURPLUS, ABSENT }

enum class SurplusReason { OTHER_HERD, NO_HERD, UNREGISTERED_TAG, EXPIRED }

data class CensusRecord(
    val id: Long,
    val operationId: Long,
    val rfidCode: String,
    val animalId: Long?,
    val status: CensusRecordStatus,
    val surplusReason: SurplusReason?,
    val recordedAt: Long,
    val tags: AnimalTags = AnimalTags.EMPTY
)

sealed interface CensusScanOutcome {
    data class Added(val record: CensusRecord) : CensusScanOutcome
    data object Duplicate : CensusScanOutcome
}
