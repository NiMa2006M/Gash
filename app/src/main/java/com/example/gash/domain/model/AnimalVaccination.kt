package com.example.gash.domain.model

data class AnimalVaccination(
    val recordId: Long,
    val operationId: Long,
    val vaccineTypeName: String,
    val injectionSite: InjectionSite,
    val doseMl: Double?,
    val operatorName: String?,
    val recordedAt: Long
)
