package com.example.gash.domain.usecase.weighing

import com.example.gash.domain.error.DomainError
import com.example.gash.domain.repository.WeighingRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class FinishWeighingSessionUseCase @Inject constructor(
    private val repository: WeighingRepository
) {
    suspend operator fun invoke(sessionId: Long): Result<Unit> {
        return try {
            val session = repository.getSession(sessionId)
            if (session == null || !session.isOpen) throw DomainError.WeighingSessionClosed

            if (repository.countRecords(sessionId) == 0) {
                repository.deleteSession(sessionId)
            } else {
                repository.finishSession(sessionId)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: DomainError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(DomainError.Unknown(e))
        }
    }
}
