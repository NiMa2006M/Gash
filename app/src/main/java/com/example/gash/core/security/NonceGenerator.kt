package com.example.gash.core.security

import java.security.SecureRandom
import javax.inject.Inject

interface NonceGenerator {
    fun generate(): String
}

class SecureNonceGenerator @Inject constructor() : NonceGenerator {
    private val random = SecureRandom()

    override fun generate(): String {
        val bytes = ByteArray(4).also { random.nextBytes(it) }
        return bytes.joinToString("") { "%02X".format(it.toInt() and 0xFF) }
    }
}