package com.example.gash.domain.model

enum class CensusMode {
    DEVICE_LAST,

    NEW
}

data class CensusOperation(
    val id: Long,
    val herdId: Long?,
    val herdName: String,
    val startedAt: Long,
    val finishedAt: Long?,
    val expectedCount: Int,
    val mode: CensusMode,
    val deviceStartedAt: Long?,
    val deviceStoppedAt: Long?
) {
    val isOpen: Boolean get() = finishedAt == null
}

data class CensusScanInput(
    val code: String,
    val readAt: Long?
)
