package com.example.gash.core.security

import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object ActivationCodeAlgorithm {

    const val CODE_LENGTH = 4
    private const val HMAC = "HmacSHA256"
    private const val CONTEXT = "ACT1"

    fun generate(
        secret: ByteArray,
        deviceId: String,
        nonce: String,
        phoneNumber: String,
        farmId: String
    ): String {
        val mac = Mac.getInstance(HMAC)
        mac.init(SecretKeySpec(secret, HMAC))
        val hash = mac.doFinal(
            "$CONTEXT|$deviceId|$nonce|$phoneNumber|$farmId".toByteArray(Charsets.UTF_8)
        )

        val offset = hash.last().toInt() and 0x0F
        val binary = ((hash[offset].toInt() and 0x7F) shl 24) or
                ((hash[offset + 1].toInt() and 0xFF) shl 16) or
                ((hash[offset + 2].toInt() and 0xFF) shl 8) or
                (hash[offset + 3].toInt() and 0xFF)

        return (binary % 10_000).toString().padStart(CODE_LENGTH, '0')
    }
}