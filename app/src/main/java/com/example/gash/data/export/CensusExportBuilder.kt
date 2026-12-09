package com.example.gash.data.export

import android.content.Context
import com.example.gash.R
import com.example.gash.core.common.formatDateTime
import com.example.gash.core.database.dao.ExportDao
import com.example.gash.core.export.Cell
import com.example.gash.core.export.Sheet
import com.example.gash.core.export.Spreadsheet
import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.CensusRecordStatus
import com.example.gash.domain.model.ExportRequest
import com.example.gash.domain.model.SurplusReason
import com.example.gash.domain.repository.CensusRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class CensusExportBuilder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val exportDao: ExportDao,
    private val censusRepository: CensusRepository
) : ExportBuilder {

    override fun canHandle(request: ExportRequest): Boolean = request is ExportRequest.CensusOperation

    override suspend fun build(request: ExportRequest): ExportDocument {
        val operationRequest = request as ExportRequest.CensusOperation
        val locale = context.resources.configuration.locales[0]

        val operation = censusRepository.getOperation(operationRequest.operationId)
            ?: throw DomainError.ExportSourceNotFound
        if (operation.isOpen) throw DomainError.ExportSourceNotFound
        val records = exportDao.getCensusRows(operation.id)
        if (records.isEmpty()) throw DomainError.NothingToExport

        val headers = listOf(
            context.getString(R.string.export_col_row),
            context.getString(R.string.export_col_census_number),
            context.getString(R.string.export_col_census_herd),
            context.getString(R.string.export_col_census_date),
            context.getString(R.string.export_col_animal_number),
            context.getString(R.string.export_col_tags),
            context.getString(R.string.export_col_rfid),
            context.getString(R.string.export_col_census_status),
            context.getString(R.string.export_col_census_reason),
            context.getString(R.string.export_col_census_read_at),
            context.getString(R.string.export_col_animal_current_herd)
        )

        val censusDate = formatDateTime(operation.startedAt, locale)

        val rows = records.mapIndexed { index, record ->
            val status = runCatching { CensusRecordStatus.valueOf(record.status) }
                .getOrDefault(CensusRecordStatus.SURPLUS)
            val reason = record.surplusReason
                ?.let { runCatching { SurplusReason.valueOf(it) }.getOrNull() }
                ?.takeIf { status == CensusRecordStatus.SURPLUS }
            val tags = listOfNotNull(record.tag1, record.tag2, record.tag3)
                .filter { it.isNotBlank() }
                .joinToString(" / ")
            val readAt = if (status == CensusRecordStatus.ABSENT) null
            else formatDateTime(record.recordedAt, locale)

            listOf(
                Cell.of((index + 1).toLong()),
                Cell.of(operation.id),
                Cell.of(operation.herdName),
                Cell.of(censusDate),
                Cell.of(record.animalId),
                Cell.of(tags),
                Cell.of(record.rfidCode),
                Cell.of(context.getString(status.labelRes())),
                Cell.of(reason?.let { context.getString(it.labelRes()) }),
                Cell.of(readAt),
                Cell.of(record.animalHerdName)
            )
        }

        val sheet = Sheet(
            name = context.getString(R.string.export_sheet_census, operation.id),
            headers = headers,
            rows = rows,
            rightToLeft = locale.isRightToLeft()
        )
        return ExportDocument("gash_census_op${operation.id}", Spreadsheet(listOf(sheet)))
    }

    private fun CensusRecordStatus.labelRes(): Int = when (this) {
        CensusRecordStatus.PRESENT -> R.string.census_stat_present
        CensusRecordStatus.ABSENT -> R.string.census_stat_absent
        CensusRecordStatus.SURPLUS -> R.string.census_stat_surplus
    }

    private fun SurplusReason.labelRes(): Int = when (this) {
        SurplusReason.OTHER_HERD -> R.string.census_reason_other_herd
        SurplusReason.NO_HERD -> R.string.census_reason_no_herd
        SurplusReason.UNREGISTERED_TAG -> R.string.census_reason_unregistered
        SurplusReason.EXPIRED -> R.string.census_reason_expired
    }
}
