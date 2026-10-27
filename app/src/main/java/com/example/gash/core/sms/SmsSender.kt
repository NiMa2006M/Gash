package com.example.gash.core.sms

interface SmsSender {
    suspend fun send(to: String, body: String): Result<Unit>
}