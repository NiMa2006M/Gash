package com.example.gash.core.weighing

import com.example.gash.core.log.CommandLogger
import com.example.gash.core.rfid.RfidConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException

class TcpStreamClient(
    private val name: String,
    private val logger: CommandLogger,
    private val silenceTimeoutMs: Int,
    private val onChunk: (String) -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow<RfidConnectionState>(RfidConnectionState.Disconnected)
    val state: StateFlow<RfidConnectionState> = _state.asStateFlow()

    private val mutex = Mutex()

    @Volatile private var socket: Socket? = null
    @Volatile private var userDisconnected = false
    private var readJob: Job? = null

    suspend fun connect(host: String, port: Int) {
        mutex.withLock {
            val current = _state.value
            if (current is RfidConnectionState.Connected || current is RfidConnectionState.Connecting) return

            userDisconnected = false
            _state.value = RfidConnectionState.Connecting

            val opened = withContext(Dispatchers.IO) { open(host, port) }
            if (opened == null) {
                _state.value = RfidConnectionState.Error("unreachable")
                return
            }

            socket = opened
            _state.value = RfidConnectionState.Connected
            readJob = scope.launch { readLoop(opened) }
        }
    }

    fun disconnect() {
        userDisconnected = true
        readJob?.cancel()
        readJob = null
        closeQuietly(socket)
        socket = null
        if (_state.value !is RfidConnectionState.Disconnected) logger.info("$name disconnected by app")
        _state.value = RfidConnectionState.Disconnected
    }

    private fun open(host: String, port: Int): Socket? {
        val candidate = Socket()
        return try {
            candidate.connect(InetSocketAddress(host, port), CONNECT_TIMEOUT_MS)
            if (silenceTimeoutMs > 0) candidate.soTimeout = silenceTimeoutMs
            logger.info("$name connected to $host:$port")
            candidate
        } catch (e: IOException) {
            logger.error("$name connect to $host:$port failed", e)
            closeQuietly(candidate)
            null
        }
    }

    private suspend fun readLoop(connected: Socket) {
        val buffer = ByteArray(BUFFER_SIZE)
        try {
            val input = withContext(Dispatchers.IO) { connected.getInputStream() }
            while (scope.isActive) {
                val count = withContext(Dispatchers.IO) { input.read(buffer) }
                if (count < 0) break
                if (count > 0) onChunk(String(buffer, 0, count, Charsets.ISO_8859_1))
            }
        } catch (_: SocketTimeoutException) {
            logger.error("$name silent for ${silenceTimeoutMs}ms")
        } catch (_: IOException) {
        } finally {
            if (!userDisconnected && socket === connected) {
                closeQuietly(connected)
                socket = null
                logger.error("$name connection lost")
                _state.value = RfidConnectionState.Error("connection lost")
            }
        }
    }

    private fun closeQuietly(target: Socket?) {
        try {
            target?.close()
        } catch (_: IOException) {
        }
    }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 2_500
        const val BUFFER_SIZE = 1024
    }
}
