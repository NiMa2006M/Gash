package com.example.gash.feature.census

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gash.R
import com.example.gash.core.log.CommandLogger
import com.example.gash.core.rfid.DeviceFetchResult
import com.example.gash.core.rfid.DeviceFetchStep
import com.example.gash.core.rfid.GaashCensusDevice
import com.example.gash.core.rfid.RfidConnectionState
import com.example.gash.core.rfid.RfidReader
import com.example.gash.core.rfid.StoredCensus
import com.example.gash.domain.model.CensusMode
import com.example.gash.domain.model.CensusOperation
import com.example.gash.domain.model.CensusScanInput
import com.example.gash.domain.usecase.census.CancelCensusOperationUseCase
import com.example.gash.domain.usecase.census.CensusDeviceStateUseCase
import com.example.gash.domain.usecase.census.FinishCensusOperationUseCase
import com.example.gash.domain.usecase.census.GetOpenCensusOperationUseCase
import com.example.gash.domain.usecase.census.ObserveCensusExpectedAnimalsUseCase
import com.example.gash.domain.usecase.census.ObserveCensusRecordsUseCase
import com.example.gash.domain.usecase.census.RegisterStoredCensusUseCase
import com.example.gash.domain.usecase.census.StartCensusOperationUseCase
import com.example.gash.domain.usecase.herd.GetHerdsUseCase
import com.example.gash.ui.helper.UiText
import com.example.gash.ui.helper.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class CensusViewModel @Inject constructor(
    getHerdsUseCase: GetHerdsUseCase,
    private val getOpenCensusOperationUseCase: GetOpenCensusOperationUseCase,
    private val startCensusOperationUseCase: StartCensusOperationUseCase,
    private val observeCensusRecordsUseCase: ObserveCensusRecordsUseCase,
    private val observeCensusExpectedAnimalsUseCase: ObserveCensusExpectedAnimalsUseCase,
    private val registerStoredCensusUseCase: RegisterStoredCensusUseCase,
    private val finishCensusOperationUseCase: FinishCensusOperationUseCase,
    private val censusDeviceStateUseCase: CensusDeviceStateUseCase,
    private val cancelCensusOperationUseCase: CancelCensusOperationUseCase,
    private val device: GaashCensusDevice,
    private val rfidReader: RfidReader,
    private val logger: CommandLogger
) : ViewModel() {

    private val _uiState = MutableStateFlow(CensusUiState())
    val uiState: StateFlow<CensusUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CensusEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<CensusEvent> = _events.asSharedFlow()

    private var recordsJob: Job? = null
    private var expectedJob: Job? = null
    private var reconnectJob: Job? = null
    private var workJob: Job? = null

    init {
        viewModelScope.launch {
            getHerdsUseCase().collect { herds -> _uiState.update { it.copy(herds = herds) } }
        }
        viewModelScope.launch {
            rfidReader.connectionState.collect { state ->
                _uiState.update { it.copy(connection = state) }
            }
        }
        viewModelScope.launch {
            val open = getOpenCensusOperationUseCase()
            if (open != null) {
                logger.info("resume operation ${open.id}, mode=${open.mode}")
                applyOperation(open)
                val (phase, failure) = resumePhase(open)
                _uiState.update { it.copy(phase = phase, failure = failure) }
            } else {
                _uiState.update { it.copy(phase = CensusPhase.SELECT_HERD) }
            }
        }
        startAutoReconnect()
    }


    fun onHerdSelected(herdId: Long) {
        val herd = _uiState.value.herds.firstOrNull { it.id == herdId } ?: return
        _uiState.update { it.copy(selectedHerd = herd, phase = CensusPhase.SELECT_MODE) }
    }

    fun onBackPressed(): Boolean {
        val state = _uiState.value
        return when (state.phase) {
            CensusPhase.SELECT_MODE -> {
                _uiState.update { it.copy(phase = CensusPhase.SELECT_HERD, selectedHerd = null) }
                true
            }
            CensusPhase.FETCHING, CensusPhase.STARTING -> true
            else -> false
        }
    }

    fun onModeSelected(mode: CensusMode) {
        val state = _uiState.value
        val herd = state.selectedHerd ?: return
        if (state.isBusy || state.phase != CensusPhase.SELECT_MODE) return

        if (!state.isConnected) {
            emitMessage(UiText.StringResource(R.string.census_error_not_connected))
            viewModelScope.launch { rfidReader.connect() }
            return
        }

        _uiState.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            startCensusOperationUseCase(herd.id, mode)
                .onSuccess { operation ->
                    applyOperation(operation)
                    logger.info("operation ${operation.id} created, mode=$mode, herd=${herd.id}")
                    if (mode == CensusMode.DEVICE_LAST) {
                        runFetch(operation, stopFirst = false)
                    } else {
                        _uiState.update { it.copy(phase = CensusPhase.READY) }
                    }
                }
                .onFailure { emitMessage(it.toUiText()) }
            _uiState.update { it.copy(isBusy = false) }
        }
    }


    fun onStartClick() {
        val state = _uiState.value
        val operation = state.operation ?: return
        if (state.phase != CensusPhase.READY) return
        if (!state.isConnected) {
            emitMessage(UiText.StringResource(R.string.census_error_not_connected))
            viewModelScope.launch { rfidReader.connect() }
            return
        }

        _uiState.update { it.copy(phase = CensusPhase.STARTING) }
        workJob?.cancel()
        workJob = viewModelScope.launch {
            val started = device.startCensus(deviceCensusName(operation))
            if (started) {
                censusDeviceStateUseCase.markStarted(operation.id)
                refreshOperation()
                _uiState.update { it.copy(phase = CensusPhase.COUNTING) }
            } else {
                emitMessage(UiText.StringResource(R.string.census_error_send_failed))
                _uiState.update { it.copy(phase = CensusPhase.READY) }
            }
        }
    }

    fun onStopClick() {
        if (_uiState.value.phase != CensusPhase.COUNTING) return
        _uiState.update { it.copy(isStopConfirmOpen = true) }
    }

    fun onDismissStop() {
        _uiState.update { it.copy(isStopConfirmOpen = false) }
    }

    fun onConfirmStop() {
        val operation = _uiState.value.operation ?: return
        _uiState.update { it.copy(isStopConfirmOpen = false) }
        runFetch(operation, stopFirst = true)
    }


    fun onRetryFetch() {
        if (_uiState.value.phase != CensusPhase.FETCH_FAILED) return
        workJob?.cancel()
        workJob = viewModelScope.launch {
            val operation = refreshOperation() ?: return@launch
            if (!_uiState.value.isConnected) rfidReader.connect()
            val stopFirst = operation.mode == CensusMode.NEW && operation.deviceStoppedAt == null
            runFetchNow(operation, stopFirst)
        }
    }

    private fun runFetch(operation: CensusOperation, stopFirst: Boolean) {
        workJob?.cancel()
        workJob = viewModelScope.launch { runFetchNow(operation, stopFirst) }
    }

    private suspend fun runFetchNow(operation: CensusOperation, stopFirst: Boolean) {
        _uiState.update {
            it.copy(
                phase = CensusPhase.FETCHING,
                failure = null,
                fetchStage = if (stopFirst) FetchStage.STOPPING else FetchStage.DOWNLOADING,
                receivedChars = 0, saveDone = 0, saveTotal = 0
            )
        }

        val onStep: (DeviceFetchStep) -> Unit = { step ->
            _uiState.update { state ->
                when (step) {
                    is DeviceFetchStep.Stopping -> state.copy(fetchStage = FetchStage.STOPPING)
                    is DeviceFetchStep.Downloading ->
                        state.copy(fetchStage = FetchStage.DOWNLOADING, receivedChars = step.receivedChars)
                    is DeviceFetchStep.Analyzing -> state.copy(fetchStage = FetchStage.ANALYZING)
                }
            }
        }

        val result = if (stopFirst) {
            device.stopAndFetch(
                onStopped = { censusDeviceStateUseCase.markStopped(operation.id) },
                onStep = onStep
            )
        } else {
            device.fetchLast(onStep)
        }

        when (result) {
            is DeviceFetchResult.Success -> saveCensus(operation, result.census)
            is DeviceFetchResult.NoResponse -> fail(FetchFailure.NO_RESPONSE)
            is DeviceFetchResult.Unreadable -> fail(FetchFailure.UNREADABLE)
            is DeviceFetchResult.NotConnected -> fail(FetchFailure.NOT_CONNECTED)
        }
    }

    private suspend fun saveCensus(operation: CensusOperation, census: StoredCensus) {
        _uiState.update {
            it.copy(fetchStage = FetchStage.SAVING, saveDone = 0, saveTotal = census.tags.size)
        }
        val scans = census.tags.map { CensusScanInput(it.code, it.readAtMillis) }

        registerStoredCensusUseCase(operation.id, scans) { done, total ->
            _uiState.update { it.copy(saveDone = done, saveTotal = total) }
        }.onFailure { error ->
            logger.error("saving tags failed", error)
            fail(FetchFailure.SAVE_FAILED)
            return
        }

        finishCensusOperationUseCase(operation.id)
            .onSuccess {
                logger.info("operation ${operation.id} finished, tags=${census.tags.size}, rounds=${census.roundCount}")
                delay(RESULT_SETTLE_MS.milliseconds)
                _uiState.update { it.copy(phase = CensusPhase.RESULT) }
                _events.tryEmit(CensusEvent.ResultReady(_uiState.value.hasDiscrepancy))
            }
            .onFailure { error ->
                logger.error("finishing operation failed", error)
                fail(FetchFailure.SAVE_FAILED)
            }
    }

    private fun fail(failure: FetchFailure) {
        logger.error("fetch failed: $failure")
        _uiState.update { it.copy(phase = CensusPhase.FETCH_FAILED, failure = failure) }
    }


    fun onCancelClick() {
        _uiState.update { it.copy(isCancelConfirmOpen = true) }
    }

    fun onDismissCancel() {
        _uiState.update { it.copy(isCancelConfirmOpen = false) }
    }

    fun onConfirmCancel() {
        val operation = _uiState.value.operation
        _uiState.update { it.copy(isCancelConfirmOpen = false) }
        if (operation == null) return

        workJob?.cancel()
        recordsJob?.cancel()
        expectedJob?.cancel()
        viewModelScope.launch {
            cancelCensusOperationUseCase(operation.id)
            logger.info("operation ${operation.id} cancelled by user")
            _uiState.update {
                it.copy(
                    operation = null, selectedHerd = null, records = emptyList(),
                    expectedAnimals = emptyList(), failure = null, phase = CensusPhase.SELECT_HERD
                )
            }
        }
    }


    fun onShowClick() {
        _uiState.update { it.copy(listFilter = CensusListFilter.SCANNED) }
    }

    fun onOpenList(filter: CensusListFilter) {
        _uiState.update { it.copy(listFilter = filter) }
    }

    fun onFilterSelected(filter: CensusListFilter) {
        _uiState.update { it.copy(listFilter = filter) }
    }

    fun onDismissList() {
        _uiState.update { it.copy(listFilter = null) }
    }

    fun onConnectionClick() {
        if (_uiState.value.isConnected) return
        viewModelScope.launch { rfidReader.connect() }
    }


    private fun resumePhase(operation: CensusOperation): Pair<CensusPhase, FetchFailure?> = when {
        operation.mode == CensusMode.DEVICE_LAST -> CensusPhase.FETCH_FAILED to FetchFailure.INTERRUPTED
        operation.deviceStoppedAt != null -> CensusPhase.FETCH_FAILED to FetchFailure.INTERRUPTED
        operation.deviceStartedAt != null -> CensusPhase.COUNTING to null
        else -> CensusPhase.READY to null
    }

    private fun deviceCensusName(operation: CensusOperation) = "H${operation.herdId ?: 0}-${operation.id}"

    private suspend fun refreshOperation(): CensusOperation? {
        val fresh = getOpenCensusOperationUseCase()
        if (fresh != null) _uiState.update { it.copy(operation = fresh) }
        return fresh
    }

    private fun applyOperation(operation: CensusOperation) {
        _uiState.update { it.copy(operation = operation) }

        recordsJob?.cancel()
        recordsJob = viewModelScope.launch {
            observeCensusRecordsUseCase(operation.id).collect { records ->
                _uiState.update { it.copy(records = records) }
            }
        }

        expectedJob?.cancel()
        val herdId = operation.herdId
        if (herdId != null) {
            expectedJob = viewModelScope.launch {
                observeCensusExpectedAnimalsUseCase(herdId).collect { animals ->
                    _uiState.update { it.copy(expectedAnimals = animals) }
                }
            }
        }
    }

    private fun startAutoReconnect() {
        if (reconnectJob?.isActive == true) return
        reconnectJob = viewModelScope.launch {
            while (isActive) {
                val state = rfidReader.connectionState.value
                if (state is RfidConnectionState.Disconnected || state is RfidConnectionState.Error) {
                    rfidReader.connect()
                }
                delay(RECONNECT_INTERVAL_MS.milliseconds)
            }
        }
    }

    private fun emitMessage(text: UiText) {
        _events.tryEmit(CensusEvent.Message(text))
    }

    override fun onCleared() {
        rfidReader.disconnect()
        super.onCleared()
    }

    private companion object {
        const val RECONNECT_INTERVAL_MS = 3_000L
        const val RESULT_SETTLE_MS = 250L
    }
}
