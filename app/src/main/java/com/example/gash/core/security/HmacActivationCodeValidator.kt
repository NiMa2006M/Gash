package com.example.gash.core.security

import java.security.MessageDigest
import javax.inject.Inject

class HmacActivationCodeValidator @Inject constructor() : ActivationCodeValidator {

    override fun validate(
        deviceId: String,
        nonce: String,
        phoneNumber: String,
        farmId: String,
        enteredCode: String
    ): Boolean {
        val expected = ActivationCodeAlgorithm.generate(
            secret = ActivationSecret.bytes,
            deviceId = deviceId,
            nonce = nonce,
            phoneNumber = phoneNumber,
            farmId = farmId
        )
        return MessageDigest.isEqual(
            expected.toByteArray(Charsets.UTF_8),
            enteredCode.trim().toByteArray(Charsets.UTF_8)
        )
    }
}