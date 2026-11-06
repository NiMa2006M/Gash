package com.example.gash.core.rfid

import kotlinx.coroutines.flow.StateFlow

data class ResponseTimeouts(
    val firstChunkMs: Long,
    val silenceMs: Long,
    val maxMs: Long
)

interface RfidReader {
    val connectionState: StateFlow<RfidConnectionState>

    suspend fun connect()
    fun disconnect()

    suspend fun send(command: String): Boolean

    suspend fun request(
        command: String,
        timeouts: ResponseTimeouts,
        onProgress: (Int) -> Unit = {}
    ): String?
}
