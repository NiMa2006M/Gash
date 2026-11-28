package com.example.gash.data.importing

import android.content.Context
import android.net.Uri
import com.example.gash.core.importing.XlsxSpreadsheetReader
import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.ParsedWeighingSheet
import com.example.gash.domain.repository.WeighingImportFileReader
import com.example.gash.domain.usecase.weighing.WeighingSheetParser
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class WeighingImportFileReaderImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val xlsxReader: XlsxSpreadsheetReader
) : WeighingImportFileReader {

    override suspend fun read(uri: String): ParsedWeighingSheet = withContext(Dispatchers.IO) {
        try {
            val stream = context.contentResolver.openInputStream(Uri.parse(uri))
                ?: throw DomainError.ImportFileUnreadable()
            val rows = stream.use { xlsxReader.readFirstSheet(it) }
            WeighingSheetParser.parse(rows)
        } catch (e: CancellationException) {
            throw e
        } catch (e: DomainError) {
            throw e
        } catch (e: Exception) {
            throw DomainError.ImportFileUnreadable(e)
        }
    }
}
