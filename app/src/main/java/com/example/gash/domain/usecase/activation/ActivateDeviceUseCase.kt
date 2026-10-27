package com.example.gash.domain.usecase.activation

import com.example.gash.core.common.toAsciiDigits
import com.example.gash.core.security.ActivationCodeValidator
import com.example.gash.core.security.DeviceIdProvider
import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.PendingActivation
import com.example.gash.domain.repository.ActivationRepository
import javax.inject.Inject

class ActivateDeviceUseCase @Inject constructor(
    private val deviceIdProvider: DeviceIdProvider,
    private val validator: ActivationCodeValidator,
    private val activationRepository: ActivationRepository
) {
    suspend operator fun invoke(
        farmName: String,
        farmId: String,
        phoneNumber: String,
        enteredCode: String
    ): Result<Unit> {
        val pending = activationRepository.getPendingActivation()
            ?: return Result.failure(DomainError.NoActivationRequest)
        if (pending.isExhausted) return Result.failure(DomainError.TooManyActivationAttempts)

        val valid = validator.validate(
            deviceId = deviceIdProvider.getDeviceId(),
            nonce = pending.nonce,
            phoneNumber = pending.phoneNumber,
            farmId = pending.farmId,
            enteredCode = enteredCode.toAsciiDigits()
        )
        if (valid) {
            activationRepository.saveActivation(farmName, farmId, phoneNumber)
            return Result.success(Unit)
        }

        val attempts = activationRepository.incrementFailedAttempts()
        return Result.failure(
            if (attempts >= PendingActivation.MAX_FAILED_ATTEMPTS) DomainError.TooManyActivationAttempts
            else DomainError.InvalidActivationCode
        )
    }
}