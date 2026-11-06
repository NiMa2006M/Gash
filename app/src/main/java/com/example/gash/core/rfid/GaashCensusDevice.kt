package com.example.gash.core.rfid

import com.example.gash.core.log.CommandLogger
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

sealed interface DeviceFetchStep {
    data object Stopping : DeviceFetchStep
    data class Downloading(val receivedChars: Int) : DeviceFetchStep
    data object Analyzing : DeviceFetchStep
}

sealed interface DeviceFetchResult {
    data class Success(val census: StoredCensus) : DeviceFetchResult
    data object NoResponse : DeviceFetchResult
    data object Unreadable : DeviceFetchResult
    data object NotConnected : DeviceFetchResult
}

@Singleton
class GaashCensusDevice @Inject constructor(
    private val reader: RfidReader,
    private val logger: CommandLogger
) {
    private val isConnected: Boolean
        get() = reader.connectionState.value is RfidConnectionState.Connected


    suspend fun startCensus(asciiName: String): Boolean {
        if (!isConnected) return false

        reader.request(GaashCommands.SEND_FILE, ARCHIVE_TIMEOUTS)
        delay(COMMAND_GAP_MS.milliseconds)

        if (!reader.send(GaashCommands.DELETE_FILE)) return false
        delay(COMMAND_GAP_MS.milliseconds)

        val started = reader.send(GaashCommands.startCensus(asciiName))
        logger.info("census start sent: $started")
        return started
    }

    suspend fun stopAndFetch(
        onStopped: suspend () -> Unit,
        onStep: (DeviceFetchStep) -> Unit
    ): DeviceFetchResult {
        if (!isConnected) return DeviceFetchResult.NotConnected

        onStep(DeviceFetchStep.Stopping)
        if (!reader.send(GaashCommands.END_CENSUS)) return DeviceFetchResult.NotConnected
        onStopped()

        delay(FILE_WRITE_GAP_MS.milliseconds)
        return fetchLast(onStep, attempts = STOP_FETCH_ATTEMPTS)
    }

    suspend fun fetchLast(
        onStep: (DeviceFetchStep) -> Unit,
        attempts: Int = 1
    ): DeviceFetchResult {
        var raw: String? = null
        repeat(attempts) { attempt ->
            if (raw != null) return@repeat
            if (!isConnected) return DeviceFetchResult.NotConnected

            onStep(DeviceFetchStep.Downloading(0))
            raw = reader.request(GaashCommands.SEND_FILE, FETCH_TIMEOUTS) { received ->
                onStep(DeviceFetchStep.Downloading(received))
            }
            if (raw == null && attempt < attempts - 1) delay(RETRY_GAP_MS.milliseconds)
        }

        val text = raw ?: return DeviceFetchResult.NoResponse

        onStep(DeviceFetchStep.Analyzing)
        val census = GaashStoredFileParser.parseLastCensus(text)
        logger.info("file parsed: tags=${census?.tags?.size ?: 0}, rounds=${census?.roundCount ?: 0}")
        return if (census == null) DeviceFetchResult.Unreadable else DeviceFetchResult.Success(census)
    }

    private companion object {
        const val COMMAND_GAP_MS = 600L
        const val FILE_WRITE_GAP_MS = 1_500L
        const val RETRY_GAP_MS = 2_000L
        const val STOP_FETCH_ATTEMPTS = 3

        val ARCHIVE_TIMEOUTS = ResponseTimeouts(firstChunkMs = 2_500, silenceMs = 1_500, maxMs = 20_000)
        val FETCH_TIMEOUTS = ResponseTimeouts(firstChunkMs = 6_000, silenceMs = 2_000, maxMs = 60_000)
    }
}
