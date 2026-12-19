package com.example.gash.domain.model

enum class TreatmentKind { INDIVIDUAL, GROUP }

data class DiseaseType(
    val id: Long,
    val name: String
)

data class Treatment(
    val id: Long,
    val diseaseTypeId: Long,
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
    val diseaseName: String,
    val treatmentId: Long?,
    val treatmentName: String,
    val dosageText: String?,
    val durationDays: Int?,
    val notes: String?,
    val saveAsDefaults: Boolean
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

data class TreatmentAnimal(
    val animalId: Long,
    val plaque: String?,
    val rfidCode: String?
)

data class DiseaseSeed(
    val name: String,
    val treatments: List<TreatmentSeed> = emptyList()
)

data class TreatmentSeed(
    val name: String,
    val dosageText: String? = null,
    val durationDays: Int? = null,
    val notes: String? = null
)