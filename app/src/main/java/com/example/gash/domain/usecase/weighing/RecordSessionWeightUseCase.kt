package com.example.gash.domain.usecase.weighing

import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.DuplicatePolicy
import com.example.gash.domain.model.WeighingRecordOutcome
import com.example.gash.domain.repository.WeighingRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import kotlin.math.roundToLong

class RecordSessionWeightUseCase @Inject constructor(
    private val repository: WeighingRepository
) {
    suspend operator fun invoke(
        sessionId: Long,
        animalId: Long,
        weightKg: Double,
        policy: DuplicatePolicy = DuplicatePolicy.ASK
    ): Result<WeighingRecordOutcome> {
        return try {
            if (!weightKg.isFinite() || weightKg <= 0.0) throw DomainError.InvalidWeight

            val session = repository.getSession(sessionId)
            if (session == null || !session.isOpen) throw DomainError.WeighingSessionClosed

            val weight = round2(weightKg)
            val now = System.currentTimeMillis()
            val existing = repository.findSessionRecord(sessionId, animalId)

            when {
                existing == null || policy == DuplicatePolicy.ADD_NEW -> {
                    val id = repository.addRecord(sessionId, animalId, weight, now)
                    Result.success(WeighingRecordOutcome.Recorded(id, weight))
                }

                policy == DuplicatePolicy.REPLACE -> {
                    repository.replaceRecord(existing.id, weight, now)
                    Result.success(WeighingRecordOutcome.Recorded(existing.id, weight))
                }

                else -> Result.success(WeighingRecordOutcome.AlreadyWeighed(existing, weight))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: DomainError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(DomainError.Unknown(e))
        }
    }

    private fun round2(value: Double): Double = (value * 100.0).roundToLong() / 100.0
}
