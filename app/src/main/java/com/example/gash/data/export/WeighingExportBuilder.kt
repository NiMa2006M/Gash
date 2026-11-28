package com.example.gash.data.export

import android.content.Context
import com.example.gash.R
import com.example.gash.core.common.formatDate
import com.example.gash.core.common.formatDateTime
import com.example.gash.core.database.dao.ExportDao
import com.example.gash.core.export.Cell
import com.example.gash.core.export.Sheet
import com.example.gash.core.export.Spreadsheet
import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.ExportRequest
import com.example.gash.domain.repository.WeighingRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlin.math.roundToLong

class WeighingExportBuilder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val exportDao: ExportDao,
    private val weighingRepository: WeighingRepository
) : ExportBuilder {

    override fun canHandle(request: ExportRequest): Boolean = request is ExportRequest.WeighingSession

    override suspend fun build(request: ExportRequest): ExportDocument {
        val sessionRequest = request as ExportRequest.WeighingSession
        val locale = context.resources.configuration.locales[0]

        val session = weighingRepository.getSession(sessionRequest.sessionId)
            ?: throw DomainError.ExportSourceNotFound
        val records = exportDao.getWeighingRows(session.id)
        if (records.isEmpty()) throw DomainError.NothingToExport

        val headers = listOf(
            context.getString(R.string.export_col_row),
            context.getString(R.string.export_col_session_number),
            context.getString(R.string.export_col_session_herd),
            context.getString(R.string.export_col_animal_number),
            context.getString(R.string.export_col_tags),
            context.getString(R.string.export_col_rfid),
            context.getString(R.string.export_col_animal_current_herd),
            context.getString(R.string.export_col_weight),
            context.getString(R.string.export_col_weight_date),
            context.getString(R.string.export_col_prev_weight),
            context.getString(R.string.export_col_prev_weight_date),
            context.getString(R.string.export_col_weight_change),
            context.getString(R.string.export_col_weight_change_percent)
        )

        val rows = records.mapIndexed { index, record ->
            val tags = listOfNotNull(record.tag1, record.tag2, record.tag3)
                .filter { it.isNotBlank() }
                .joinToString(" / ")
            val previous = record.previousWeightKg
            val change = previous?.let { round2(record.weightKg - it) }
            val changePercent = previous?.takeIf { it > 0.0 }?.let { round2((record.weightKg - it) / it * 100.0) }
            val weighedAt = if (session.isImported) formatDate(record.recordedAt, locale)
            else formatDateTime(record.recordedAt, locale)
            listOf(
                Cell.of((index + 1).toLong()),
                Cell.of(session.id),
                Cell.of(session.herdName),
                Cell.of(record.animalId),
                Cell.of(tags),
                Cell.of(record.rfidCode),
                Cell.of(record.animalHerdName),
                Cell.of(record.weightKg),
                Cell.of(weighedAt),
                Cell.of(previous),
                Cell.of(record.previousRecordedAt?.let { formatDate(it, locale) }),
                Cell.of(change),
                Cell.of(changePercent)
            )
        }

        val sheet = Sheet(
            name = context.getString(R.string.export_sheet_weighing, session.id),
            headers = headers,
            rows = rows,
            rightToLeft = locale.isRightToLeft()
        )
        return ExportDocument("gash_weighing_session${session.id}", Spreadsheet(listOf(sheet)))
    }

    private fun round2(value: Double): Double = (value * 100.0).roundToLong() / 100.0
}
