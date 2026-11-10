package com.example.gash.data.export

import android.content.Context
import com.example.gash.R
import com.example.gash.core.database.dao.ExportDao
import com.example.gash.core.export.Cell
import com.example.gash.core.export.Sheet
import com.example.gash.core.export.Spreadsheet
import com.example.gash.core.time.formatDateTime
import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.ExportRequest
import com.example.gash.domain.repository.WeighingRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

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
            context.getString(R.string.export_col_weight_date)
        )

        val rows = records.mapIndexed { index, record ->
            val tags = listOfNotNull(record.tag1, record.tag2, record.tag3)
                .filter { it.isNotBlank() }
                .joinToString(" / ")
            listOf(
                Cell.of((index + 1).toLong()),
                Cell.of(session.id),
                Cell.of(session.herdName),
                Cell.of(record.animalId),
                Cell.of(tags),
                Cell.of(record.rfidCode),
                Cell.of(record.animalHerdName),
                Cell.of(record.weightKg),
                Cell.of(formatDateTime(record.recordedAt, locale))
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
}
