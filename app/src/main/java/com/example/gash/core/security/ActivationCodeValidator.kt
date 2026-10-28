package com.example.gash.core.security

interface ActivationCodeValidator {
    fun validate(
        deviceId: String,
        nonce: String,
        phoneNumber: String,
        enteredCode: String
    ): Boolean
}