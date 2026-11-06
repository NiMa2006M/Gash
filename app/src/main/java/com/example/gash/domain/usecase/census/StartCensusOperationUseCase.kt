package com.example.gash.domain.usecase.census

import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.CensusMode
import com.example.gash.domain.model.CensusOperation
import com.example.gash.domain.repository.CensusRepository
import com.example.gash.domain.repository.HerdRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class StartCensusOperationUseCase @Inject constructor(
    private val censusRepository: CensusRepository,
    private val herdRepository: HerdRepository
) {
    suspend operator fun invoke(herdId: Long, mode: CensusMode): Result<CensusOperation> {
        return try {
            censusRepository.getOpenOperation()?.let { return Result.success(it) }

            val herd = herdRepository.getHerd(herdId) ?: throw DomainError.CensusHerdNotFound
            val id = censusRepository.createOperation(herd, mode)
            val operation = censusRepository.getOperation(id) ?: throw DomainError.CensusHerdNotFound
            Result.success(operation)
        } catch (e: CancellationException) {
            throw e
        } catch (e: DomainError) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(DomainError.Unknown(e))
        }
    }
}
