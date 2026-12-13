package com.example.gash.domain.model

enum class TreatmentKind { INDIVIDUAL, GROUP }

data class DiseaseType(
    val id: Long,
    val name: String
)

data class TreatmentProtocol(
    val id: Long,
    val diseaseTypeId: Long,
    val name: String,
    val dosageText: String?,
    val durationDays: Int?,
    val notes: String?
)

data class TreatmentDetails(
    val name: String,
    val dosageText: String? = null,
    val durationDays: Int? = null,
    val notes: String? = null
)

data class TreatmentRequest(
    val kind: TreatmentKind,
    val animalId: Long?,
    val plaque: String?,
    val herdId: Long?,
    val herdName: String?,
    val diseaseTypeId: Long,
    val protocolId: Long?,
    val details: TreatmentDetails,
    val saveAsProtocol: Boolean
)

data class TreatmentSaved(
    val operationId: Long,
    val animalCount: Int
)

data class TreatmentHistoryItem(
    val id: Long,
    val kind: TreatmentKind,
    val diseaseName: String,
    val treatmentName: String,
    val dosageText: String?,
    val durationDays: Int?,
    val notes: String?,
    val herdName: String?,
    val treatedAt: Long,
    val animalCount: Int,
    val firstAnimalId: Long?,
    val firstPlaque: String?
)

data class AnimalTreatment(
    val recordId: Long,
    val operationId: Long,
    val kind: TreatmentKind,
    val diseaseName: String,
    val treatmentName: String,
    val dosageText: String?,
    val durationDays: Int?,
    val notes: String?,
    val herdName: String?,
    val treatedAt: Long
)

data class DiseaseSeed(
    val name: String,
    val protocols: List<ProtocolSeed> = emptyList()
)

data class ProtocolSeed(
    val name: String,
    val dosageText: String? = null,
    val durationDays: Int? = null,
    val notes: String? = null
)
