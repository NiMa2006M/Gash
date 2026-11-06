package com.example.gash.domain.usecase.census

import com.example.gash.domain.repository.CensusRepository
import javax.inject.Inject


class CensusDeviceStateUseCase @Inject constructor(
    private val repository: CensusRepository
) {
    suspend fun markStarted(operationId: Long) = repository.markDeviceStarted(operationId)

    suspend fun markStopped(operationId: Long) = repository.markDeviceStopped(operationId)
}
