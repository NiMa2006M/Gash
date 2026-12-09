package com.example.gash.domain.model

data class CensusOperationSummary(
    val id: Long,
    val herdName: String,
    val startedAt: Long,
    val finishedAt: Long?,
    val presentCount: Int,
    val absentCount: Int,
    val surplusCount: Int
) {
    val isOpen: Boolean get() = finishedAt == null

    val scannedCount: Int get() = presentCount + surplusCount
}
