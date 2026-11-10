package com.example.gash.domain.usecase.weighing

import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.WeighingSession
import com.example.gash.domain.repository.HerdRepository
import com.example.gash.domain.repository.WeighingRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class StartWeighingSessionUseCase @Inject constructor(
    private val weighingRepository: WeighingRepository,
    private val herdRepository: HerdRepository
) {
    suspend operator fun invoke(herdId: Long): Result<WeighingSession> {
        return try {

            weighingRepository.getOpenSession()?.let { return Result.success(it) }

            val herd = herdRepository.getHerd(herdId) ?: throw DomainError.WeighingHerdNotFound
            val id = weighingRepository.createSession(herd)
            val session = weighingRepository.getSession(id) ?: throw DomainError.WeighingHerdNotFound
            Result.success(session)
        } catch (e: CancellationException) {
            throw e
        } catch (e: DomainError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(DomainError.Unknown(e))
        }
    }
}
