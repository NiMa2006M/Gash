package com.example.gash.domain.model

data class PendingActivation(
    val nonce: String,
    val phoneNumber: String,
    val farmId: String,
    val failedAttempts: Int
) {
    val isExhausted: Boolean get() = failedAttempts >= MAX_FAILED_ATTEMPTS

    companion object {
        const val MAX_FAILED_ATTEMPTS = 5
    }
}