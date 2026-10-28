package com.example.gash.domain.usecase.activation

import com.example.gash.core.sms.ActivationSmsConfig
import com.example.gash.core.sms.SmsSender
import com.example.gash.domain.model.ActivationRequest
import javax.inject.Inject

class SendActivationRequestUseCase @Inject constructor(
    private val smsSender: SmsSender
) {
    suspend operator fun invoke(request: ActivationRequest): Result<Unit> =
        smsSender.send(ActivationSmsConfig.OPERATOR_PHONE_NUMBER, request.messageText)
}