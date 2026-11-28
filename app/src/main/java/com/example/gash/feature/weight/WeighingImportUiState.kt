package com.example.gash.feature.weight

import com.example.gash.domain.model.Herd
import com.example.gash.domain.model.ParsedWeighingSheet
import com.example.gash.domain.model.WeighingImportResult
import com.example.gash.ui.helper.UiText

data class ImportDateFields(
    val year: String = "",
    val month: String = "",
    val day: String = ""
)

enum class ImportDateField { YEAR, MONTH, DAY }

data class WeighingImportUiState(
    val herds: List<Herd> = emptyList(),
    val sheet: ParsedWeighingSheet? = null,
    val selectedHerdId: Long? = null,
    val date: ImportDateFields = ImportDateFields(),
    val isReading: Boolean = false,
    val isImporting: Boolean = false,
    val error: UiText? = null,
    val result: WeighingImportResult? = null
) {
    val canImport: Boolean
        get() = sheet != null && selectedHerdId != null && !isReading && !isImporting && result == null
}
