package com.example.gash.core.weighing

import com.example.gash.core.log.CommandLogger
import com.example.gash.core.rfid.RfidConnectionState
import com.example.gash.domain.model.RfidReaderType
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class LiveRfidClient @Inject constructor(
    private val logger: CommandLogger
) {
    @Volatile private var parser = RfidStreamParser(RfidReaderType.GAASH)

    private val _scans = MutableSharedFlow<TagScan>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val scans: Flow<TagScan> = _scans.asSharedFlow()

    private val _rawChunks = MutableSharedFlow<String>(
        extraBufferCapacity = 256,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val rawChunks: Flow<String> = _rawChunks.asSharedFlow()

    private val _battery = MutableStateFlow<Int?>(null)
    val batteryPercent: StateFlow<Int?> = _battery.asStateFlow()

    private val client = TcpStreamClient(
        name = "rfid",
        logger = logger,
        silenceTimeoutMs = 0
    ) { chunk ->
        _rawChunks.tryEmit(chunk)
        parser.feed(chunk).forEach { scan ->
            scan.batteryPercent?.let { _battery.value = it }
            _scans.tryEmit(scan)
        }
    }

    val state: StateFlow<RfidConnectionState> get() = client.state

    suspend fun connect(host: String, port: Int, readerType: RfidReaderType) {
        parser = RfidStreamParser(readerType)
        client.connect(host, port)
    }

    fun disconnect() {
        client.disconnect()
        _battery.value = null
    }
}
