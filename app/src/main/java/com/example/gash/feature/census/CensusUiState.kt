package com.example.gash.feature.census

import com.example.gash.core.rfid.RfidConnectionState
import com.example.gash.domain.model.Animal
import com.example.gash.domain.model.AnimalTags
import com.example.gash.domain.model.CensusMode
import com.example.gash.domain.model.CensusOperation
import com.example.gash.domain.model.CensusRecord
import com.example.gash.domain.model.CensusRecordStatus
import com.example.gash.domain.model.Herd
import com.example.gash.domain.model.SurplusReason
import com.example.gash.ui.helper.UiText

enum class CensusCategory { PRESENT, ABSENT, SURPLUS }

enum class CensusListFilter { SCANNED, PRESENT, ABSENT, SURPLUS }

enum class CensusPhase {
    LOADING,
    SELECT_HERD,
    SELECT_MODE,

    READY,

    STARTING,

    COUNTING,

    FETCHING,

    FETCH_FAILED,
    RESULT
}

enum class FetchStage { STOPPING, DOWNLOADING, ANALYZING, SAVING }

enum class FetchFailure { NOT_CONNECTED, NO_RESPONSE, UNREADABLE, SAVE_FAILED, INTERRUPTED }

data class CensusListItem(
    val key: String,
    val code: String,
    val tags: AnimalTags,
    val category: CensusCategory,
    val reason: SurplusReason?,
    val time: Long?
)

sealed interface CensusEvent {
    data class ResultReady(val hasDiscrepancy: Boolean) : CensusEvent
    data class Message(val text: UiText) : CensusEvent
}

data class CensusUiState(
    val phase: CensusPhase = CensusPhase.LOADING,
    val herds: List<Herd> = emptyList(),
    val selectedHerd: Herd? = null,
    val operation: CensusOperation? = null,

    val connection: RfidConnectionState = RfidConnectionState.Disconnected,

    val expectedAnimals: List<Animal> = emptyList(),
    val records: List<CensusRecord> = emptyList(),

    val fetchStage: FetchStage = FetchStage.DOWNLOADING,
    val receivedChars: Int = 0,
    val saveDone: Int = 0,
    val saveTotal: Int = 0,
    val failure: FetchFailure? = null,

    val listFilter: CensusListFilter? = null,
    val isStopConfirmOpen: Boolean = false,
    val isCancelConfirmOpen: Boolean = false,
    val isBusy: Boolean = false
) {
    val isConnected: Boolean get() = connection is RfidConnectionState.Connected

    val herdName: String get() = operation?.herdName ?: selectedHerd?.name.orEmpty()

    val mode: CensusMode? get() = operation?.mode

    private val scannedRecords: List<CensusRecord>
        get() = records.filter { it.status != CensusRecordStatus.ABSENT }

    val scannedCount: Int get() = scannedRecords.size
    val presentCount: Int get() = records.count { it.status == CensusRecordStatus.PRESENT }
    val surplusCount: Int get() = records.count { it.status == CensusRecordStatus.SURPLUS }

    val absentAnimals: List<Animal>
        get() {
            val presentIds = records
                .filter { it.status == CensusRecordStatus.PRESENT }
                .mapNotNull { it.animalId }
                .toSet()
            return expectedAnimals.filter { it.id !in presentIds }
        }

    val absentCount: Int get() = absentAnimals.size
    val expectedCount: Int get() = expectedAnimals.size
    val hasDiscrepancy: Boolean get() = absentCount > 0 || surplusCount > 0

    fun countFor(filter: CensusListFilter): Int = when (filter) {
        CensusListFilter.SCANNED -> scannedCount
        CensusListFilter.PRESENT -> presentCount
        CensusListFilter.ABSENT -> absentCount
        CensusListFilter.SURPLUS -> surplusCount
    }

    fun itemsFor(filter: CensusListFilter): List<CensusListItem> {
        fun CensusRecord.toItem() = CensusListItem(
            key = "r$id",
            code = rfidCode,
            tags = tags,
            category = category(),
            reason = surplusReason,
            time = recordedAt
        )

        return when (filter) {
            CensusListFilter.SCANNED -> scannedRecords.map { it.toItem() }
            CensusListFilter.PRESENT -> scannedRecords
                .filter { it.status == CensusRecordStatus.PRESENT }
                .map { it.toItem() }
            CensusListFilter.SURPLUS -> scannedRecords
                .filter { it.status == CensusRecordStatus.SURPLUS }
                .map { it.toItem() }
            CensusListFilter.ABSENT -> absentAnimals.map { animal ->
                CensusListItem(
                    key = "a${animal.id}",
                    code = animal.activeRfidCode.orEmpty(),
                    tags = animal.tags,
                    category = CensusCategory.ABSENT,
                    reason = null,
                    time = null
                )
            }
        }
    }
}

fun CensusRecord.category(): CensusCategory = when (status) {
    CensusRecordStatus.PRESENT -> CensusCategory.PRESENT
    CensusRecordStatus.SURPLUS -> CensusCategory.SURPLUS
    CensusRecordStatus.ABSENT -> CensusCategory.ABSENT
}
