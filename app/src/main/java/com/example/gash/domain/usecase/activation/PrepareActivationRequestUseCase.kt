package com.example.gash.domain.usecase.activation

import com.example.gash.core.common.isValidPhoneNumber
import com.example.gash.core.common.toNormalizedPhoneNumber
import com.example.gash.core.security.DeviceIdProvider
import com.example.gash.core.security.NonceGenerator
import com.example.gash.core.sms.ActivationSmsFormat
import com.example.gash.core.sms.ActivationSmsMessage
import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.ActivationRequest
import com.example.gash.domain.repository.ActivationRepository
import javax.inject.Inject

class PrepareActivationRequestUseCase @Inject constructor(
    private val deviceIdProvider: DeviceIdProvider,
    private val activationRepository: ActivationRepository,
    private val nonceGenerator: NonceGenerator
) {
    suspend operator fun invoke(
        farmName: String,
        phoneNumber: String
    ): Result<ActivationRequest> {
        val phone = phoneNumber.toNormalizedPhoneNumber()
        if (!phone.isValidPhoneNumber()) return Result.failure(DomainError.InvalidPhoneNumber)

        val pending = activationRepository.getPendingActivation()
        val reusable = pending != null &&
                pending.phoneNumber == phone &&
                !pending.isExhausted
        val nonce = if (reusable) pending!!.nonce else nonceGenerator.generate()


        if (!reusable) activationRepository.savePendingActivation(nonce, phone)

        val text = ActivationSmsFormat.encode(
            ActivationSmsMessage(
                deviceId = deviceIdProvider.getDeviceId(),
                nonce = nonce,
                phoneNumber = phone,
                farmName = farmName
            )
        )
        return Result.success(ActivationRequest(phone, text))
    }
}