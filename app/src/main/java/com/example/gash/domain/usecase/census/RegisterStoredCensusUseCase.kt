package com.example.gash.domain.usecase.census

import com.example.gash.domain.model.CensusScanInput
import com.example.gash.domain.model.CensusScanOutcome
import javax.inject.Inject

class RegisterStoredCensusUseCase @Inject constructor(
    private val registerCensusScanUseCase: RegisterCensusScanUseCase
) {
    data class Summary(val added: Int, val duplicates: Int)

    suspend operator fun invoke(
        operationId: Long,
        scans: List<CensusScanInput>,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): Result<Summary> {
        var added = 0
        var duplicates = 0
        scans.forEachIndexed { index, scan ->
            val result = registerCensusScanUseCase(operationId, scan.code, scan.readAt)
            val outcome = result.getOrElse { return Result.failure(it) }
            if (outcome is CensusScanOutcome.Added) added++ else duplicates++
            onProgress(index + 1, scans.size)
        }
        return Result.success(Summary(added = added, duplicates = duplicates))
    }
}
