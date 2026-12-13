package com.example.gash.data.mapper

import com.example.gash.core.database.dao.AnimalTreatmentRow
import com.example.gash.core.database.dao.TreatmentHistoryRow
import com.example.gash.core.database.entity.DiseaseTypeEntity
import com.example.gash.core.database.entity.TreatmentProtocolEntity
import com.example.gash.domain.model.AnimalTreatment
import com.example.gash.domain.model.DiseaseType
import com.example.gash.domain.model.TreatmentHistoryItem
import com.example.gash.domain.model.TreatmentKind
import com.example.gash.domain.model.TreatmentProtocol

private fun String.toTreatmentKind(): TreatmentKind =
    TreatmentKind.entries.firstOrNull { it.name == this } ?: TreatmentKind.INDIVIDUAL

fun DiseaseTypeEntity.toDomain() = DiseaseType(id = id, name = name)

fun TreatmentProtocolEntity.toDomain() = TreatmentProtocol(
    id = id,
    diseaseTypeId = diseaseTypeId,
    name = name,
    dosageText = dosageText,
    durationDays = durationDays,
    notes = notes
)

fun TreatmentHistoryRow.toDomain() = TreatmentHistoryItem(
    id = id,
    kind = kind.toTreatmentKind(),
    diseaseName = diseaseName,
    treatmentName = treatmentName,
    dosageText = dosageText,
    durationDays = durationDays,
    notes = notes,
    herdName = herdName,
    treatedAt = treatedAt,
    animalCount = animalCount,
    firstAnimalId = firstAnimalId,
    firstPlaque = firstPlaque
)

fun AnimalTreatmentRow.toDomain() = AnimalTreatment(
    recordId = recordId,
    operationId = operationId,
    kind = kind.toTreatmentKind(),
    diseaseName = diseaseName,
    treatmentName = treatmentName,
    dosageText = dosageText,
    durationDays = durationDays,
    notes = notes,
    herdName = herdName,
    treatedAt = treatedAt
)
