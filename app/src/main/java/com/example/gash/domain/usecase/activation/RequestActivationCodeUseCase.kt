package com.example.gash.domain.usecase.activation

import com.example.gash.core.common.isValidPhoneNumber
import com.example.gash.core.common.toNormalizedPhoneNumber
import com.example.gash.core.security.DeviceIdProvider
import com.example.gash.core.security.NonceGenerator
import com.example.gash.core.sms.ActivationSmsConfig
import com.example.gash.core.sms.ActivationSmsFormat
import com.example.gash.core.sms.ActivationSmsMessage
import com.example.gash.core.sms.SmsSender
import com.example.gash.domain.error.DomainError
import com.example.gash.domain.repository.ActivationRepository
import javax.inject.Inject

class RequestActivationCodeUseCase @Inject constructor(
    private val deviceIdProvider: DeviceIdProvider,
    private val smsSender: SmsSender,
    private val activationRepository: ActivationRepository,
    private val nonceGenerator: NonceGenerator
) {
    suspend operator fun invoke(
        farmName: String,
        farmId: String,
        phoneNumber: String
    ): Result<String> {
        val phone = phoneNumber.toNormalizedPhoneNumber()
        if (!phone.isValidPhoneNumber()) return Result.failure(DomainError.InvalidPhoneNumber)

        val cleanFarmId = ActivationSmsFormat.sanitize(farmId)

        val pending = activationRepository.getPendingActivation()
        val reusable = pending != null &&
                pending.phoneNumber == phone &&
                pending.farmId == cleanFarmId &&
                !pending.isExhausted
        val nonce = if (reusable) pending!!.nonce else nonceGenerator.generate()

        val body = ActivationSmsFormat.encode(
            ActivationSmsMessage(
                deviceId = deviceIdProvider.getDeviceId(),
                nonce = nonce,
                phoneNumber = phone,
                farmId = cleanFarmId,
                farmName = farmName
            )
        )

        val sendResult = smsSender.send(ActivationSmsConfig.OPERATOR_PHONE_NUMBER, body)
        sendResult.exceptionOrNull()?.let { return Result.failure(it) }

        if (!reusable) activationRepository.savePendingActivation(nonce, phone, cleanFarmId)
        return Result.success(phone)
    }
}