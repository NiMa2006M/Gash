package com.example.gash.domain.usecase.weighing

import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.ParsedWeighingSheet
import com.example.gash.domain.repository.WeighingImportFileReader
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class ReadWeighingImportFileUseCase @Inject constructor(
    private val reader: WeighingImportFileReader
) {
    suspend operator fun invoke(uri: String): Result<ParsedWeighingSheet> {
        return try {
            val sheet = reader.read(uri)
            if (sheet.rows.isEmpty()) throw DomainError.NoValidImportRows
            Result.success(sheet)
        } catch (e: CancellationException) {
            throw e
        } catch (e: DomainError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(DomainError.ImportFileUnreadable(e))
        }
    }
}
