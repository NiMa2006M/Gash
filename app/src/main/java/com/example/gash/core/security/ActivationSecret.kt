package com.example.gash.core.security

internal object ActivationSecret {
    private const val SECRET = "14110313"

    val bytes: ByteArray = SECRET.toByteArray(Charsets.UTF_8)
}