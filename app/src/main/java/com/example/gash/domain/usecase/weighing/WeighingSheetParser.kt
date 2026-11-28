package com.example.gash.domain.usecase.weighing


import com.example.gash.core.common.toDecimalOrNull
import com.example.gash.core.common.withAsciiDigits
import com.example.gash.core.importing.SheetRow
import com.example.gash.domain.model.ImportedWeightRow
import com.example.gash.domain.model.ParsedWeighingSheet

object WeighingSheetParser {

    const val MAX_WEIGHT_KG = 2000.0

    fun parse(rows: List<SheetRow>): ParsedWeighingSheet {
        val latestByTag = LinkedHashMap<String, ImportedWeightRow>()
        val invalid = mutableListOf<Int>()
        var duplicates = 0
        var seenFirstDataRow = false

        for (row in rows) {
            val tagCell = row.cell(TAG_COLUMN)
            val weightCell = row.cell(WEIGHT_COLUMN)
            val tagText = tagCell?.text?.trim().orEmpty()
            val weightText = weightCell?.text?.trim().orEmpty()
            if (tagText.isEmpty() && weightText.isEmpty()) continue

            val isFirst = !seenFirstDataRow
            seenFirstDataRow = true

            val weight = weightText.takeIf { it.isNotEmpty() }?.toDecimalOrNull()
            if (weight == null && isFirst) continue // ردیف عنوان

            val tag = tagText.withAsciiDigits().filterNot { it.isWhitespace() }
            val weightOk = weight != null && weight.isFinite() && weight > 0.0 && weight <= MAX_WEIGHT_KG
            if (tag.isEmpty() || !weightOk) {
                invalid += row.number
                continue
            }

            val parsed = ImportedWeightRow(
                sheetRow = row.number,
                tagCode = tag,
                weightKg = weight!!,
                fromNumericCell = tagCell?.isNumber == true
            )
            if (latestByTag.put(tag, parsed) != null) duplicates++
        }

        return ParsedWeighingSheet(
            rows = latestByTag.values.toList(),
            invalidRows = invalid,
            mergedDuplicates = duplicates
        )
    }

    private const val TAG_COLUMN = 0
    private const val WEIGHT_COLUMN = 1
}
