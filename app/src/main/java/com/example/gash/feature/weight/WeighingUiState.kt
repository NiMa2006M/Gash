package com.example.gash.feature.weight

import com.example.gash.core.rfid.RfidConnectionState
import com.example.gash.core.weighing.WeighingEngine
import com.example.gash.domain.model.Animal
import com.example.gash.domain.model.AnimalTags
import com.example.gash.domain.model.Herd
import com.example.gash.domain.model.HerdMatch
import com.example.gash.domain.model.WeighingRecord
import com.example.gash.domain.model.WeighingSession
import com.example.gash.domain.model.WeighingSettings
import com.example.gash.ui.helper.UiText

enum class WeighingPhase { LOADING, SELECT_HERD, WEIGHING }

enum class IdentitySource { RFID, MANUAL }

data class WeighingAnimalInfo(
    val animalId: Long?,
    val tags: AnimalTags,
    val rfidCode: String?,
    val herdMatch: HerdMatch?,
    val previousWeightKg: Double?,
    val previousWeightRecordedAt: Long?,
    val source: IdentitySource,
    val isUnknown: Boolean = false,
    val isExpired: Boolean = false
)

data class ManualEntryState(
    val query: String = "",
    val results: List<Animal> = emptyList(),
    val searched: Boolean = false
)

data class UnknownTagPrompt(val code: String, val weightKg: Double)

data class DuplicatePrompt(
    val animalId: Long,
    val tags: AnimalTags,
    val existingWeightKg: Double,
    val newWeightKg: Double
)

sealed interface WeighingEvent {
    data object Identified : WeighingEvent

    data class Recorded(val warning: Boolean) : WeighingEvent

    data object SessionFinished : WeighingEvent
    data class Message(val text: UiText) : WeighingEvent
}

data class WeighingUiState(
    val phase: WeighingPhase = WeighingPhase.LOADING,
    val herds: List<Herd> = emptyList(),
    val session: WeighingSession? = null,
    val settings: WeighingSettings = WeighingSettings.DEFAULT,

    val scaleState: RfidConnectionState = RfidConnectionState.Disconnected,
    val rfidState: RfidConnectionState = RfidConnectionState.Disconnected,
    val batteryPercent: Int? = null,

    val liveWeightKg: Float? = null,
    val stage: WeighingEngine.Stage = WeighingEngine.Stage.IDLE,
    val collectProgress: Float = 0f,
    val tagCountdown: Int? = null,

    val animal: WeighingAnimalInfo? = null,
    val finalWeightKg: Double? = null,
    val isRemeasuring: Boolean = false,

    val herdAnimals: List<Animal> = emptyList(),
    val records: List<WeighingRecord> = emptyList(),

    val manualEntry: ManualEntryState? = null,
    val unknownPrompt: UnknownTagPrompt? = null,
    val duplicatePrompt: DuplicatePrompt? = null,
    val isFinishConfirmOpen: Boolean = false,
    val isRecordsSheetOpen: Boolean = false,
    val isSettingsSheetOpen: Boolean = false,
    val isCalibrating: Boolean = false,
    val isBusy: Boolean = false
) {
    val isScaleConnected: Boolean get() = scaleState is RfidConnectionState.Connected
    val isRfidConnected: Boolean get() = rfidState is RfidConnectionState.Connected

    val herdName: String get() = session?.herdName.orEmpty()

    val sessionCount: Int get() = records.size
    val sessionTotalKg: Double get() = records.sumOf { it.weightKg }
    val sessionAverageKg: Double get() = if (records.isEmpty()) 0.0 else sessionTotalKg / records.size

    val herdAnimalCount: Int get() = herdAnimals.size

    val weighedInHerdCount: Int
        get() {
            val herdIds = herdAnimals.map { it.id }.toSet()
            return records.map { it.animalId }.filter { it in herdIds }.toSet().size
        }

    val recentRecords: List<WeighingRecord>
        get() = records.take(settings.recentRecordsCount)

    val lastRecord: WeighingRecord? get() = records.firstOrNull()
}
