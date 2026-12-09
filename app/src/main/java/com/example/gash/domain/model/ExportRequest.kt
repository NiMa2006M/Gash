package com.example.gash.domain.model

sealed interface ExportRequest {
    data object AnimalsWeights : ExportRequest
    data class VaccinationOperation(val operationId: Long) : ExportRequest
    data class WeighingSession(val sessionId: Long) : ExportRequest
    data class CensusOperation(val operationId: Long) : ExportRequest
}