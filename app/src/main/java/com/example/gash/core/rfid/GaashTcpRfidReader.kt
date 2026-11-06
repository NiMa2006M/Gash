package com.example.gash.core.rfid

import com.example.gash.core.log.CommandLogger
import com.example.gash.core.network.ReaderAddressResolver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds


@Singleton
class GaashTcpRfidReader @Inject constructor(
    private val addressResolver: ReaderAddressResolver,
    private val logger: CommandLogger
) : RfidReader {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _connectionState = MutableStateFlow<RfidConnectionState>(RfidConnectionState.Disconnected)
    override val connectionState: StateFlow<RfidConnectionState> = _connectionState.asStateFlow()

    private val connectMutex = Mutex()
    private val writeMutex = Mutex()

    @Volatile private var socket: Socket? = null
    @Volatile private var userDisconnected = false
    @Volatile private var capture: Channel<String>? = null
    private var readJob: Job? = null

    override suspend fun connect() {
        connectMutex.withLock {
            val state = _connectionState.value
            if (state is RfidConnectionState.Connected || state is RfidConnectionState.Connecting) return

            userDisconnected = false
            _connectionState.value = RfidConnectionState.Connecting

            val opened = withContext(Dispatchers.IO) { openSocket() }
            if (opened == null) {
                logger.error("connect failed: reader not reachable")
                _connectionState.value = RfidConnectionState.Error("reader not reachable")
                return
            }

            socket = opened
            _connectionState.value = RfidConnectionState.Connected
            readJob = scope.launch { readLoop(opened) }
        }
    }

    override fun disconnect() {
        userDisconnected = true
        readJob?.cancel()
        readJob = null
        closeQuietly(socket)
        socket = null
        if (_connectionState.value !is RfidConnectionState.Disconnected) {
            logger.info("disconnected by app")
        }
        _connectionState.value = RfidConnectionState.Disconnected
    }

    override suspend fun send(command: String): Boolean {
        val current = socket
        if (current == null) {
            logger.error("send skipped (not connected): $command")
            return false
        }
        return withContext(Dispatchers.IO) {
            writeMutex.withLock {
                try {
                    val out = current.getOutputStream()
                    out.write(command.toByteArray(Charsets.US_ASCII))
                    out.flush()
                    logger.tx(command)
                    true
                } catch (e: IOException) {
                    logger.error("send failed: $command", e)
                    false
                }
            }
        }
    }

    override suspend fun request(
        command: String,
        timeouts: ResponseTimeouts,
        onProgress: (Int) -> Unit
    ): String? {
        val channel = Channel<String>(Channel.UNLIMITED)
        capture = channel
        try {
            if (!send(command)) return null

            val text = StringBuilder()
            var wait = timeouts.firstChunkMs
            withTimeoutOrNull(timeouts.maxMs.milliseconds) {
                while (true) {
                    val chunk = withTimeoutOrNull(wait.milliseconds) { channel.receive() } ?: break
                    text.append(chunk)
                    onProgress(text.length)
                    wait = timeouts.silenceMs
                }
            }

            if (text.isEmpty()) {
                logger.info("no response to: $command")
                return null
            }
            logger.rx(text.toString())
            return text.toString()
        } finally {
            capture = null
            channel.close()
        }
    }

    private fun openSocket(): Socket? {
        val hosts = addressResolver.candidateHosts()
        logger.info("connecting, candidates: ${hosts.joinToString()}")
        for (host in hosts) {
            val candidate = Socket()
            try {
                candidate.connect(InetSocketAddress(host, PORT), CONNECT_TIMEOUT_MS)
                addressResolver.rememberWorking(host)
                logger.info("connected to $host:$PORT")
                return candidate
            } catch (e: IOException) {
                logger.error("connect to $host failed", e)
                closeQuietly(candidate)
            }
        }
        return null
    }

    private suspend fun readLoop(connected: Socket) {
        val buffer = CharArray(1024)
        try {
            val reader = withContext(Dispatchers.IO) {
                connected.getInputStream()
            }.bufferedReader()
            while (scope.isActive) {
                val count = withContext(Dispatchers.IO) {
                    reader.read(buffer)
                }
                if (count < 0) break
                val chunk = String(buffer, 0, count)

                val currentCapture = capture
                if (currentCapture != null) {
                    currentCapture.trySend(chunk)
                } else {
                    logger.rx("(unsolicited) $chunk")
                }
            }
        } catch (_: IOException) {
        } finally {
            if (!userDisconnected && socket === connected) {
                closeQuietly(connected)
                socket = null
                logger.error("connection lost")
                _connectionState.value = RfidConnectionState.Error("connection lost")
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
        const val PORT = 3313
        const val CONNECT_TIMEOUT_MS = 2_500
    }
}
