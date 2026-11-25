package com.example.gash.feature.weight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gash.R
import com.example.gash.core.common.withAsciiDigits
import com.example.gash.core.log.CommandLogger
import com.example.gash.core.network.ReaderAddressResolver
import com.example.gash.core.rfid.RfidConnectionState
import com.example.gash.core.weighing.LiveRfidClient
import com.example.gash.core.weighing.TagScan
import com.example.gash.core.weighing.WeighingEngine
import com.example.gash.core.weighing.WeightBridgeClient
import com.example.gash.domain.model.AnimalTags
import com.example.gash.domain.model.DuplicatePolicy
import com.example.gash.domain.model.HerdMatch
import com.example.gash.domain.model.WeighingIdentity
import com.example.gash.domain.model.WeighingRecord
import com.example.gash.domain.model.WeighingRecordOutcome
import com.example.gash.domain.model.WeighingSession
import com.example.gash.domain.model.WeighingSettings
import com.example.gash.domain.usecase.animal.RegisterAnimalUseCase
import com.example.gash.domain.usecase.herd.GetHerdsUseCase
import com.example.gash.domain.usecase.weighing.FinishWeighingSessionUseCase
import com.example.gash.domain.usecase.weighing.FindAnimalsByManualTagUseCase
import com.example.gash.domain.usecase.weighing.GetOpenWeighingSessionUseCase
import com.example.gash.domain.usecase.weighing.IdentifyWeighingAnimalUseCase
import com.example.gash.domain.usecase.weighing.ObserveWeighingHerdAnimalsUseCase
import com.example.gash.domain.usecase.weighing.ObserveWeighingRecordsUseCase
import com.example.gash.domain.usecase.weighing.ObserveWeighingSettingsUseCase
import com.example.gash.domain.usecase.weighing.RecordSessionWeightUseCase
import com.example.gash.domain.usecase.weighing.SaveWeighingSettingsUseCase
import com.example.gash.domain.usecase.weighing.StartWeighingSessionUseCase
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
import kotlinx.coroutines.withTimeoutOrNull
import java.text.NumberFormat
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class WeighingViewModel @Inject constructor(
    getHerdsUseCase: GetHerdsUseCase,
    observeSettings: ObserveWeighingSettingsUseCase,
    private val saveSettings: SaveWeighingSettingsUseCase,
    private val getOpenSession: GetOpenWeighingSessionUseCase,
    private val startSession: StartWeighingSessionUseCase,
    private val finishSession: FinishWeighingSessionUseCase,
    private val observeRecords: ObserveWeighingRecordsUseCase,
    private val observeHerdAnimals: ObserveWeighingHerdAnimalsUseCase,
    private val identifyAnimal: IdentifyWeighingAnimalUseCase,
    private val findByManualTag: FindAnimalsByManualTagUseCase,
    private val recordWeight: RecordSessionWeightUseCase,
    private val registerAnimal: RegisterAnimalUseCase,
    private val scaleClient: WeightBridgeClient,
    private val rfidClient: LiveRfidClient,
    private val addressResolver: ReaderAddressResolver,
    private val logger: CommandLogger
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeighingUiState())
    val uiState: StateFlow<WeighingUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<WeighingEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<WeighingEvent> = _events.asSharedFlow()

    private var engine = WeighingEngine(engineSettings(WeighingSettings.DEFAULT))

    private var screenActive = false

    private var currentIdentity: WeighingIdentity? = null

    private var linksJob: Job? = null
    private var recordsJob: Job? = null
    private var animalsJob: Job? = null
    private var tagTimerJob: Job? = null
    private var identityJob: Job? = null
    private var searchJob: Job? = null
    private var calibrationJob: Job? = null

    init {
        viewModelScope.launch {
            getHerdsUseCase().collect { herds -> _uiState.update { it.copy(herds = herds) } }
        }
        viewModelScope.launch { observeSettings().collect { onSettingsChanged(it) } }
        viewModelScope.launch { scaleClient.state.collect { s -> _uiState.update { it.copy(scaleState = s) } } }
        viewModelScope.launch { rfidClient.state.collect { s -> _uiState.update { it.copy(rfidState = s) } } }
        viewModelScope.launch {
            rfidClient.batteryPercent.collect { p -> _uiState.update { it.copy(batteryPercent = p) } }
        }
        viewModelScope.launch { scaleClient.weights.collect { handleWeight(it) } }
        viewModelScope.launch { rfidClient.scans.collect { handleScan(it) } }
        viewModelScope.launch {
            val open = getOpenSession()
            if (open != null) {
                logger.info("weighing: resume session ${open.id}")
                applySession(open)
            } else {
                _uiState.update { it.copy(phase = WeighingPhase.SELECT_HERD) }
            }
        }
    }


    fun setActive(active: Boolean) {
        if (screenActive == active) return
        screenActive = active
        if (active) {
            if (_uiState.value.session != null) startLinks()
        } else {
            stopLinks()
        }
    }


    fun onHerdSelected(herdId: Long) {
        if (_uiState.value.isBusy) return
        _uiState.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            startSession(herdId)
                .onSuccess { session ->
                    logger.info("weighing: session ${session.id} started, herd=$herdId")
                    applySession(session)
                }
                .onFailure { emitMessage(it.toUiText()) }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun onFinishClick() {
        _uiState.update { it.copy(isFinishConfirmOpen = true) }
    }

    fun onDismissFinish() {
        _uiState.update { it.copy(isFinishConfirmOpen = false) }
    }

    fun onConfirmFinish() {
        val session = _uiState.value.session ?: return
        _uiState.update { it.copy(isFinishConfirmOpen = false, isBusy = true) }
        viewModelScope.launch {
            finishSession(session.id)
                .onSuccess {
                    logger.info("weighing: session ${session.id} finished")
                    stopLinks()
                    recordsJob?.cancel()
                    animalsJob?.cancel()
                    _uiState.update {
                        it.copy(
                            phase = WeighingPhase.SELECT_HERD, session = null, records = emptyList(),
                            herdAnimals = emptyList(), animal = null, finalWeightKg = null,
                            liveWeightKg = null, isRemeasuring = false
                        )
                    }
                    _events.tryEmit(WeighingEvent.SessionFinished)
                }
                .onFailure { emitMessage(it.toUiText()) }
            _uiState.update { it.copy(isBusy = false) }
        }
    }


    private fun handleWeight(weightKg: Float) {
        if (_uiState.value.session == null) return

        val event = engine.onWeight(weightKg)
        _uiState.update {
            it.copy(liveWeightKg = weightKg, stage = engine.stage, collectProgress = engine.progress)
        }

        when (event) {
            is WeighingEngine.Event.Arrived -> onAnimalArrived()
            is WeighingEngine.Event.Left -> onAnimalLeft()
            is WeighingEngine.Event.Stable -> onStableWeight(event.weightKg)
            null -> Unit
        }
    }

    private fun onAnimalArrived() {
        cancelTagTimer()
        val state = _uiState.value
        _uiState.update {
            it.copy(
                finalWeightKg = null,
                manualEntry = null,
                animal = if (it.isRemeasuring) it.animal else null
            )
        }
        if (!state.isRemeasuring) currentIdentity = null

        // در بازخوانی دام از قبل شناخته‌شده است و مستقیم وارد محاسبه می‌شویم.
        if (engine.stage != WeighingEngine.Stage.WAITING_ID) return

        val settings = state.settings
        when {
            !settings.rfidEnabled -> openManualEntry()
            settings.tagWaitSeconds > 0 -> startTagTimer(settings.tagWaitSeconds)
        }
    }

    private fun onAnimalLeft() {
        cancelTagTimer()
        _uiState.update { it.copy(manualEntry = null, tagCountdown = null) }
    }

    private fun handleScan(scan: TagScan) {
        val session = _uiState.value.session ?: return
        if (engine.stage != WeighingEngine.Stage.WAITING_ID) return
        if (!engine.identify()) return

        cancelTagTimer()
        _uiState.update {
            it.copy(stage = engine.stage, collectProgress = engine.progress, manualEntry = null)
        }
        _events.tryEmit(WeighingEvent.Identified)
        logger.info("weighing: tag ${scan.code}")

        identityJob = viewModelScope.launch {
            identifyAnimal.byRfid(scan.code, session.herdId)
                .onSuccess { applyIdentity(it, IdentitySource.RFID) }
                .onFailure { emitMessage(it.toUiText()) }
        }
    }

    private fun applyIdentity(identity: WeighingIdentity, source: IdentitySource) {
        currentIdentity = identity
        val info = when (identity) {
            is WeighingIdentity.Known -> WeighingAnimalInfo(
                animalId = identity.animal.id,
                tags = identity.animal.tags,
                rfidCode = identity.rfidCode,
                herdMatch = identity.herdMatch,
                previousWeightKg = identity.previousWeightKg,
                previousWeightRecordedAt = identity.previousWeightRecordedAt,
                source = source
            )

            is WeighingIdentity.UnknownTag -> WeighingAnimalInfo(
                animalId = null, tags = AnimalTags.EMPTY, rfidCode = identity.code,
                herdMatch = null, previousWeightKg = null, previousWeightRecordedAt = null, source = source, isUnknown = true
            )

            is WeighingIdentity.Expired -> WeighingAnimalInfo(
                animalId = identity.animal.id, tags = identity.animal.tags,
                rfidCode = identity.animal.activeRfidCode, herdMatch = null,
                previousWeightKg = null, previousWeightRecordedAt = null, source = source, isExpired = true
            )
        }
        _uiState.update { it.copy(animal = info) }
    }

    private fun onStableWeight(weightKg: Float) {
        viewModelScope.launch {
            identityJob?.join()
            val weight = round2(weightKg.toDouble())
            val state = _uiState.value
            val session = state.session ?: return@launch
            _uiState.update { it.copy(finalWeightKg = weight, stage = engine.stage, collectProgress = 1f) }

            when (val identity = currentIdentity) {
                is WeighingIdentity.Known -> {
                    val policy = if (state.isRemeasuring) DuplicatePolicy.REPLACE else DuplicatePolicy.ASK
                    record(
                        sessionId = session.id,
                        animalId = identity.animal.id,
                        tags = identity.animal.tags,
                        weightKg = weight,
                        policy = policy,
                        warning = identity.herdMatch != HerdMatch.IN_HERD
                    )
                    _uiState.update { it.copy(isRemeasuring = false) }
                }

                is WeighingIdentity.UnknownTag ->
                    _uiState.update { it.copy(unknownPrompt = UnknownTagPrompt(identity.code, weight)) }

                is WeighingIdentity.Expired -> {
                    emitMessage(UiText.StringResource(R.string.weighing_msg_expired))
                    _events.tryEmit(WeighingEvent.Recorded(warning = true))
                }

                null -> Unit
            }
        }
    }

    private suspend fun record(
        sessionId: Long,
        animalId: Long,
        tags: AnimalTags,
        weightKg: Double,
        policy: DuplicatePolicy,
        warning: Boolean
    ) {
        recordWeight(sessionId, animalId, weightKg, policy)
            .onSuccess { outcome ->
                when (outcome) {
                    is WeighingRecordOutcome.Recorded -> {
                        logger.info("weighing: animal=$animalId weight=${outcome.weightKg} session=$sessionId")
                        _events.tryEmit(WeighingEvent.Recorded(warning))
                    }

                    is WeighingRecordOutcome.AlreadyWeighed -> _uiState.update {
                        it.copy(
                            duplicatePrompt = DuplicatePrompt(
                                animalId = animalId,
                                tags = tags,
                                existingWeightKg = outcome.existing.weightKg,
                                newWeightKg = outcome.newWeightKg
                            )
                        )
                    }
                }
            }
            .onFailure { emitMessage(it.toUiText()) }
    }


    fun onDuplicateChoice(policy: DuplicatePolicy?) {
        val prompt = _uiState.value.duplicatePrompt ?: return
        val session = _uiState.value.session ?: return
        _uiState.update { it.copy(duplicatePrompt = null) }
        if (policy == null || policy == DuplicatePolicy.ASK) return

        viewModelScope.launch {
            record(session.id, prompt.animalId, prompt.tags, prompt.newWeightKg, policy, warning = false)
        }
    }

    fun onUnknownConfirm() {
        val prompt = _uiState.value.unknownPrompt ?: return
        val session = _uiState.value.session ?: return
        _uiState.update { it.copy(unknownPrompt = null) }

        viewModelScope.launch {
            registerAnimal(session.herdId, prompt.code, AnimalTags.EMPTY)
                .onSuccess { animalId ->
                    logger.info("weighing: registered new animal $animalId for tag ${prompt.code}")
                    identifyAnimal.byAnimal(animalId, session.herdId)
                        .onSuccess { applyIdentity(it, IdentitySource.RFID) }
                    record(session.id, animalId, AnimalTags.EMPTY, prompt.weightKg, DuplicatePolicy.ASK, warning = false)
                }
                .onFailure { emitMessage(it.toUiText()) }
        }
    }

    fun onUnknownDismiss() {
        _uiState.update { it.copy(unknownPrompt = null) }
    }

    fun onRecordsSheet(open: Boolean) {
        _uiState.update { it.copy(isRecordsSheetOpen = open) }
    }

    fun onSettingsSheet(open: Boolean) {
        _uiState.update { it.copy(isSettingsSheetOpen = open) }
    }


    fun onManualClick() {
        if (engine.stage != WeighingEngine.Stage.WAITING_ID) {
            emitMessage(UiText.StringResource(R.string.weighing_msg_not_on_scale))
            return
        }
        cancelTagTimer()
        openManualEntry()
    }

    private fun openManualEntry() {
        _uiState.update { it.copy(manualEntry = ManualEntryState(), tagCountdown = null) }
    }

    fun onManualDismiss() {
        searchJob?.cancel()
        _uiState.update { it.copy(manualEntry = null) }
    }

    fun onManualQueryChange(rawQuery: String) {
        val query = rawQuery.withAsciiDigits()
        _uiState.update { it.copy(manualEntry = (it.manualEntry ?: ManualEntryState()).copy(query = query)) }
        searchJob?.cancel()
        if (query.isBlank()) {
            _uiState.update { it.copy(manualEntry = it.manualEntry?.copy(results = emptyList(), searched = false)) }
            return
        }
        val herdId = _uiState.value.session?.herdId
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS.milliseconds)
            val results = findByManualTag(query, herdId)
            _uiState.update { it.copy(manualEntry = it.manualEntry?.copy(results = results, searched = true)) }
        }
    }

    fun onManualSelect(animalId: Long) {
        selectManually(animalId)
    }

    fun onManualRegisterNew() {
        val query = _uiState.value.manualEntry?.query?.trim().orEmpty()
        val session = _uiState.value.session ?: return
        if (query.isEmpty()) return

        viewModelScope.launch {
            registerAnimal(session.herdId, query, AnimalTags.EMPTY)
                .onSuccess { animalId -> selectManually(animalId) }
                .onFailure { emitMessage(it.toUiText()) }
        }
    }

    private fun selectManually(animalId: Long) {
        val session = _uiState.value.session ?: return
        searchJob?.cancel()
        if (!engine.identify()) {
            _uiState.update { it.copy(manualEntry = null) }
            emitMessage(UiText.StringResource(R.string.weighing_msg_not_on_scale))
            return
        }
        cancelTagTimer()
        _uiState.update {
            it.copy(manualEntry = null, stage = engine.stage, collectProgress = engine.progress)
        }
        _events.tryEmit(WeighingEvent.Identified)

        identityJob = viewModelScope.launch {
            identifyAnimal.byAnimal(animalId, session.herdId)
                .onSuccess { applyIdentity(it, IdentitySource.MANUAL) }
                .onFailure { emitMessage(it.toUiText()) }
        }
    }


    fun onRemeasureClick() {
        val state = _uiState.value
        val session = state.session ?: return
        val last = state.lastRecord ?: return

        cancelTagTimer()
        viewModelScope.launch {
            identifyAnimal.byAnimal(last.animalId, session.herdId)
                .onSuccess { identity ->
                    applyIdentity(identity, IdentitySource.MANUAL)
                    engine.armRemeasure()
                    _uiState.update {
                        it.copy(
                            isRemeasuring = true, finalWeightKg = null, manualEntry = null,
                            stage = engine.stage, collectProgress = engine.progress
                        )
                    }
                }
                .onFailure { emitMessage(it.toUiText()) }
        }
    }

    fun onCancelRemeasure() {
        engine.reset()
        currentIdentity = null
        _uiState.update {
            it.copy(isRemeasuring = false, animal = null, stage = engine.stage, collectProgress = 0f)
        }
    }


    fun onCalibrateClick() {
        val state = _uiState.value
        if (state.isCalibrating) return
        if (!state.isScaleConnected) {
            emitMessage(UiText.StringResource(R.string.weighing_msg_scale_not_connected))
            return
        }

        calibrationJob = viewModelScope.launch {
            _uiState.update { it.copy(isCalibrating = true) }
            var count = 0
            val startNanos = System.nanoTime()
            withTimeoutOrNull(CALIBRATION_MS.milliseconds) {
                scaleClient.weights.collect { count++ }
            }
            val seconds = (System.nanoTime() - startNanos) / NANOS_PER_SECOND

            if (count >= MIN_CALIBRATION_SAMPLES && seconds > 0.0) {
                val rate = ((count / seconds) * 10).roundToInt() / 10f
                saveSettings(_uiState.value.settings.copy(samplesPerSecond = rate))
                logger.info("weighing: calibrated sample rate = $rate/s")
                emitMessage(
                    UiText.StringResource(
                        R.string.weighing_msg_calibrated,
                        arrayOf(NumberFormat.getInstance().format(rate.toDouble()))
                    )
                )
            } else {
                emitMessage(UiText.StringResource(R.string.weighing_msg_calibration_failed))
            }
            _uiState.update { it.copy(isCalibrating = false) }
        }
    }


    private fun applySession(session: WeighingSession) {
        _uiState.update { it.copy(session = session, phase = WeighingPhase.WEIGHING) }

        recordsJob?.cancel()
        recordsJob = viewModelScope.launch {
            observeRecords(session.id).collect { records: List<WeighingRecord> ->
                _uiState.update { it.copy(records = records) }
            }
        }

        animalsJob?.cancel()
        val herdId = session.herdId
        if (herdId != null) {
            animalsJob = viewModelScope.launch {
                observeHerdAnimals(herdId).collect { animals ->
                    _uiState.update { it.copy(herdAnimals = animals) }
                }
            }
        }

        if (screenActive) startLinks()
    }

    private fun onSettingsChanged(settings: WeighingSettings) {
        val old = _uiState.value.settings
        _uiState.update { it.copy(settings = settings) }
        engine.updateSettings(engineSettings(settings))

        val linkChanged = connectionKey(old) != connectionKey(settings)
        if (linkChanged && screenActive && _uiState.value.session != null) {
            stopLinks()
            startLinks()
        }
    }

    private fun startLinks() {
        if (linksJob?.isActive == true) return
        linksJob = viewModelScope.launch {
            while (isActive) {
                val settings = _uiState.value.settings
                ensureScale(settings)
                ensureRfid(settings)
                delay(RECONNECT_INTERVAL_MS.milliseconds)
            }
        }
    }

    private fun stopLinks() {
        linksJob?.cancel()
        linksJob = null
        scaleClient.disconnect()
        rfidClient.disconnect()
        cancelTagTimer()
        searchJob?.cancel()
        engine.reset()
        currentIdentity = null
        _uiState.update {
            it.copy(
                liveWeightKg = null, stage = engine.stage, collectProgress = 0f, tagCountdown = null,
                manualEntry = null, animal = null, isRemeasuring = false
            )
        }
    }

    private suspend fun ensureScale(settings: WeighingSettings) {
        val state = scaleClient.state.value
        if (state is RfidConnectionState.Connected || state is RfidConnectionState.Connecting) return
        val host = addressResolver.hostFor(settings.scaleLastOctet) ?: return
        scaleClient.connect(host, settings.scalePort)
    }

    private suspend fun ensureRfid(settings: WeighingSettings) {
        if (!settings.rfidEnabled) {
            if (rfidClient.state.value !is RfidConnectionState.Disconnected) rfidClient.disconnect()
            return
        }
        val state = rfidClient.state.value
        if (state is RfidConnectionState.Connected || state is RfidConnectionState.Connecting) return
        val host = addressResolver.hostFor(settings.rfidLastOctet) ?: return
        rfidClient.connect(host, settings.rfidPort, settings.rfidReader)
    }

    private fun startTagTimer(seconds: Int) {
        cancelTagTimer()
        tagTimerJob = viewModelScope.launch {
            for (left in seconds downTo 1) {
                _uiState.update { it.copy(tagCountdown = left) }
                delay(1_000.milliseconds)
            }
            _uiState.update { it.copy(tagCountdown = null) }
            if (engine.stage == WeighingEngine.Stage.WAITING_ID) openManualEntry()
        }
    }

    private fun cancelTagTimer() {
        tagTimerJob?.cancel()
        tagTimerJob = null
        _uiState.update { it.copy(tagCountdown = null) }
    }

    private fun emitMessage(text: UiText) {
        _events.tryEmit(WeighingEvent.Message(text))
    }

    private fun round2(value: Double): Double = (value * 100.0).roundToLong() / 100.0

    override fun onCleared() {
        stopLinks()
        super.onCleared()
    }

    private companion object {
        const val RECONNECT_INTERVAL_MS = 3_000L
        const val SEARCH_DEBOUNCE_MS = 250L
        const val CALIBRATION_MS = 8_000L
        const val MIN_CALIBRATION_SAMPLES = 8
        const val NANOS_PER_SECOND = 1_000_000_000.0

        fun engineSettings(s: WeighingSettings) = WeighingEngine.Settings(
            minWeightKg = s.minAnimalWeightKg,
            toleranceKg = s.toleranceKg,
            windowSize = s.windowSize
        )

        fun connectionKey(s: WeighingSettings) = listOf(
            s.scaleLastOctet, s.scalePort, s.rfidLastOctet, s.rfidPort,
            s.rfidReader.name, s.rfidEnabled
        )
    }
}
