package com.example.gash.domain.model

data class ActivationRequest(
    val phoneNumber: String,
    val messageText: String
)