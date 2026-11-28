package com.example.gash.domain.model

data class ImportedWeightRow(
    val sheetRow: Int,
    val tagCode: String,
    val weightKg: Double,
    val fromNumericCell: Boolean
)

data class ParsedWeighingSheet(
    val rows: List<ImportedWeightRow>,
    val invalidRows: List<Int>,
    val mergedDuplicates: Int
)

data class WeighingImportResult(
    val sessionId: Long,
    val weighedCount: Int,
    val newAnimalCount: Int,
    val ignoredDuplicateCount: Int,
    val skippedExpiredCount: Int
)
