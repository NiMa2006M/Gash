package com.example.gash.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gash.core.network.ReaderAddressResolver
import com.example.gash.core.rfid.RfidConnectionState
import com.example.gash.core.weighing.LiveRfidClient
import com.example.gash.core.weighing.ReaderDebugLogger
import com.example.gash.core.weighing.WeightBridgeClient
import com.example.gash.domain.model.WeighingSettings
import com.example.gash.domain.usecase.weighing.ObserveWeighingSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReaderDebugLogEntry(
    val timestampMs: Long,
    val text: String
)

data class ReaderDebugUiState(
    val settings: WeighingSettings = WeighingSettings.DEFAULT,
    val scaleState: RfidConnectionState = RfidConnectionState.Disconnected,
    val rfidState: RfidConnectionState = RfidConnectionState.Disconnected,
    val scaleLogs: List<ReaderDebugLogEntry> = emptyList(),
    val rfidLogs: List<ReaderDebugLogEntry> = emptyList(),
    val scaleReceivedCount: Int = 0,
    val rfidReceivedCount: Int = 0,
    val scaleAddress: String = "—",
    val rfidAddress: String = "—",
    val scaleFileSizeBytes: Long = 0,
    val rfidFileSizeBytes: Long = 0
)

@HiltViewModel
class ReaderDebugViewModel @Inject constructor(
    observeWeighingSettings: ObserveWeighingSettingsUseCase,
    private val addressResolver: ReaderAddressResolver,
    private val scaleClient: WeightBridgeClient,
    private val rfidClient: LiveRfidClient,
    private val fileLogger: ReaderDebugLogger
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReaderDebugUiState())
    val uiState: StateFlow<ReaderDebugUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeWeighingSettings().collect { settings ->
                _uiState.update {
                    it.copy(
                        settings = settings,
                        scaleAddress = formatAddress(settings.scaleLastOctet, settings.scalePort),
                        rfidAddress = formatAddress(settings.rfidLastOctet, settings.rfidPort)
                    )
                }
            }
        }
        viewModelScope.launch {
            scaleClient.state.collect { state ->
                _uiState.update { it.copy(scaleState = state) }
            }
        }
        viewModelScope.launch {
            rfidClient.state.collect { state ->
                _uiState.update { it.copy(rfidState = state) }
            }
        }
        viewModelScope.launch {
            scaleClient.rawChunks.collect { chunk ->
                fileLogger.appendScale(chunk)
                _uiState.update { state ->
                    state.copy(
                        scaleLogs = appendLog(state.scaleLogs, chunk),
                        scaleReceivedCount = state.scaleReceivedCount + 1,
                        scaleFileSizeBytes = fileLogger.scaleFile()?.length() ?: 0L
                    )
                }
            }
        }
        viewModelScope.launch {
            rfidClient.rawChunks.collect { chunk ->
                fileLogger.appendRfid(chunk)
                _uiState.update { state ->
                    state.copy(
                        rfidLogs = appendLog(state.rfidLogs, chunk),
                        rfidReceivedCount = state.rfidReceivedCount + 1,
                        rfidFileSizeBytes = fileLogger.rfidFile()?.length() ?: 0L
                    )
                }
            }
        }
    }

    fun connectScale() {
        val settings = _uiState.value.settings
        val host = addressResolver.hostFor(settings.scaleLastOctet) ?: return
        viewModelScope.launch { scaleClient.connect(host, settings.scalePort) }
    }

    fun disconnectScale() {
        scaleClient.disconnect()
    }

    fun connectRfid() {
        val settings = _uiState.value.settings
        if (!settings.rfidEnabled) return
        val host = addressResolver.hostFor(settings.rfidLastOctet) ?: return
        viewModelScope.launch { rfidClient.connect(host, settings.rfidPort, settings.rfidReader) }
    }

    fun disconnectRfid() {
        rfidClient.disconnect()
    }

    fun clearScaleLogs() {
        fileLogger.clearScale()
        _uiState.update {
            it.copy(
                scaleLogs = emptyList(),
                scaleReceivedCount = 0,
                scaleFileSizeBytes = fileLogger.scaleFile()?.length() ?: 0L
            )
        }
    }

    fun clearRfidLogs() {
        fileLogger.clearRfid()
        _uiState.update {
            it.copy(
                rfidLogs = emptyList(),
                rfidReceivedCount = 0,
                rfidFileSizeBytes = fileLogger.rfidFile()?.length() ?: 0L
            )
        }
    }

    fun scaleLogPath(): String? = fileLogger.scaleFile()?.absolutePath

    fun rfidLogPath(): String? = fileLogger.rfidFile()?.absolutePath

    override fun onCleared() {
        scaleClient.disconnect()
        rfidClient.disconnect()
        super.onCleared()
    }

    private fun appendLog(current: List<ReaderDebugLogEntry>, chunk: String): List<ReaderDebugLogEntry> {
        val entry = ReaderDebugLogEntry(System.currentTimeMillis(), sanitize(chunk))
        val combined = current + entry
        return if (combined.size > MAX_LOG_ENTRIES) {
            combined.subList(combined.size - MAX_LOG_ENTRIES, combined.size).toList()
        } else {
            combined
        }
    }

    private fun formatAddress(lastOctet: Int, port: Int): String {
        val host = addressResolver.hostFor(lastOctet)
        return if (host != null) "$host:$port" else "—:$port"
    }


    private fun sanitize(chunk: String): String {
        val sb = StringBuilder(chunk.length + 8)
        for (ch in chunk) {
            when (ch) {
                '\r' -> sb.append("\\r")
                '\n' -> sb.append("\\n")
                '\t' -> sb.append("\\t")
                else -> {
                    val code = ch.code
                    if (code in 32..126) {
                        sb.append(ch)
                    } else {
                        sb.append(String.format("\\x%02X", code))
                    }
                }
            }
        }
        val result = sb.toString()
        return if (result.length > MAX_ENTRY_CHARS) {
            result.substring(0, MAX_ENTRY_CHARS) + "…[+${result.length - MAX_ENTRY_CHARS} chars]"
        } else {
            result
        }
    }

    private companion object {
        const val MAX_LOG_ENTRIES = 200
        const val MAX_ENTRY_CHARS = 1_000
    }
}
