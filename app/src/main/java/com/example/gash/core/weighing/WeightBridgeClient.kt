package com.example.gash.core.weighing

import com.example.gash.core.log.CommandLogger
import com.example.gash.core.rfid.RfidConnectionState
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject

class WeightBridgeClient @Inject constructor(
    logger: CommandLogger
) {
    private val parser = ScaleStreamParser()

    private val _weights = MutableSharedFlow<Float>(
        extraBufferCapacity = 256,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val weights: Flow<Float> = _weights.asSharedFlow()

    private val client = TcpStreamClient(
        name = "scale",
        logger = logger,
        silenceTimeoutMs = SILENCE_TIMEOUT_MS
    ) { chunk ->
        parser.feed(chunk).forEach { _weights.tryEmit(it) }
    }

    val state: StateFlow<RfidConnectionState> get() = client.state

    suspend fun connect(host: String, port: Int) {
        parser.reset()
        client.connect(host, port)
    }

    fun disconnect() = client.disconnect()

    private companion object {
        const val SILENCE_TIMEOUT_MS = 5_000
    }
}
