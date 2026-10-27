package com.example.gash.core.security

internal object ActivationSecret {
    // TODO: replace with a long random value (e.g. `openssl rand -base64 32`).
    private const val SECRET = "14110313"

    val bytes: ByteArray = SECRET.toByteArray(Charsets.UTF_8)
}