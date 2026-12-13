package com.example.gash.feature.animal

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.gash.core.navigation.GashRoute
import com.example.gash.domain.model.AnimalTags
import com.example.gash.domain.model.WeightRecord
import com.example.gash.domain.usecase.animal.AssignRfidTagUseCase
import com.example.gash.domain.usecase.animal.ExpireAnimalUseCase
import com.example.gash.domain.usecase.animal.MoveAnimalToHerdUseCase
import com.example.gash.domain.usecase.animal.ObserveAnimalUseCase
import com.example.gash.domain.usecase.animal.ObserveRfidHistoryUseCase
import com.example.gash.domain.usecase.animal.RemoveRfidTagUseCase
import com.example.gash.domain.usecase.animal.RestoreAnimalUseCase
import com.example.gash.domain.usecase.animal.UpdateAnimalTagsUseCase
import com.example.gash.domain.usecase.herd.GetHerdsUseCase
import com.example.gash.domain.usecase.herd.ObserveHerdUseCase
import com.example.gash.domain.usecase.settings.ObserveTagSettingsUseCase
import com.example.gash.domain.usecase.treatment.ObserveAnimalTreatmentsUseCase
import com.example.gash.domain.usecase.vaccination.ObserveAnimalVaccinationsUseCase
import com.example.gash.domain.usecase.weight.DeleteWeightRecordUseCase
import com.example.gash.domain.usecase.weight.GetWeightHistoryUseCase
import com.example.gash.domain.usecase.weight.RecordWeightUseCase
import com.example.gash.ui.helper.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AnimalDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeAnimalUseCase: ObserveAnimalUseCase,
    private val observeHerdUseCase: ObserveHerdUseCase,
    private val getHerdsUseCase: GetHerdsUseCase,
    private val getWeightHistoryUseCase: GetWeightHistoryUseCase,
    private val recordWeightUseCase: RecordWeightUseCase,
    private val deleteWeightRecordUseCase: DeleteWeightRecordUseCase,
    private val moveAnimalToHerdUseCase: MoveAnimalToHerdUseCase,
    private val expireAnimalUseCase: ExpireAnimalUseCase,
    private val restoreAnimalUseCase: RestoreAnimalUseCase,
    private val observeTagSettingsUseCase: ObserveTagSettingsUseCase,
    private val updateAnimalTagsUseCase: UpdateAnimalTagsUseCase,
    private val assignRfidTagUseCase: AssignRfidTagUseCase,
    private val removeRfidTagUseCase: RemoveRfidTagUseCase,
    private val observeRfidHistoryUseCase: ObserveRfidHistoryUseCase,
    private val observeAnimalVaccinationsUseCase: ObserveAnimalVaccinationsUseCase,
    private val observeAnimalTreatmentsUseCase: ObserveAnimalTreatmentsUseCase
) : ViewModel() {

    private val animalId: Long = savedStateHandle.toRoute<GashRoute.AnimalDetail>().animalId

    private val _uiState = MutableStateFlow(AnimalDetailUiState())
    val uiState: StateFlow<AnimalDetailUiState> = _uiState.asStateFlow()

    private var herdJob: Job? = null
    private var availableHerdsJob: Job? = null
    private var observedHerdId: Long? = null
    private var herdObserved = false

    init {
        viewModelScope.launch {
            observeAnimalUseCase(animalId).collect { animal ->
                _uiState.update { it.copy(animal = animal) }
                observeHerdInfo(animal?.herdId)
            }
        }
        viewModelScope.launch {
            getWeightHistoryUseCase(animalId).collect { history ->
                _uiState.update { it.copy(weightHistory = history) }
            }
        }
        viewModelScope.launch {
            observeAnimalVaccinationsUseCase(animalId).collect { list ->
                _uiState.update { it.copy(vaccinations = list) }
            }
        }
        viewModelScope.launch {
            observeAnimalTreatmentsUseCase(animalId).collect { list ->
                _uiState.update { it.copy(treatments = list) }
            }
        }
        viewModelScope.launch {
            observeRfidHistoryUseCase(animalId).collect { list ->
                _uiState.update { it.copy(rfidHistory = list) }
            }
        }
        viewModelScope.launch {
            observeTagSettingsUseCase()
                .map { it.enabledTags }
                .distinctUntilChanged()
                .collect { tags -> _uiState.update { it.copy(enabledTags = tags) } }
        }
    }

    private fun observeHerdInfo(herdId: Long?) {
        if (herdObserved && herdId == observedHerdId) return
        herdObserved = true
        observedHerdId = herdId
        herdJob?.cancel()
        if (herdId == null) {
            _uiState.update { it.copy(herd = null) }
            return
        }
        herdJob = viewModelScope.launch {
            observeHerdUseCase(herdId).collect { herd ->
                _uiState.update { it.copy(herd = herd) }
            }
        }
    }


    fun onRecordWeightClick() {
        _uiState.update { it.copy(isRecordWeightSheetOpen = true, error = null) }
    }

    fun onDismissRecordWeight() {
        _uiState.update { it.copy(isRecordWeightSheetOpen = false, error = null) }
    }

    fun onConfirmRecordWeight(weightKg: Double) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = recordWeightUseCase(animalId, weightKg)
            _uiState.update {
                if (result.isSuccess) it.copy(isSubmitting = false, isRecordWeightSheetOpen = false, error = null)
                else it.copy(isSubmitting = false, error = result.exceptionOrNull()?.toUiText())
            }
        }
    }

    fun onDeleteWeightClick(record: WeightRecord) {
        _uiState.update { it.copy(weightPendingDelete = record) }
    }

    fun onDismissDeleteWeight() {
        _uiState.update { it.copy(weightPendingDelete = null) }
    }

    fun onConfirmDeleteWeight() {
        val record = _uiState.value.weightPendingDelete ?: return
        viewModelScope.launch {
            deleteWeightRecordUseCase(animalId, record.id)
            _uiState.update { it.copy(weightPendingDelete = null) }
        }
    }

    fun onEditRfidClick() {
        _uiState.update { it.copy(isEditRfidSheetOpen = true, error = null) }
    }

    fun onDismissEditRfid() {
        _uiState.update { it.copy(isEditRfidSheetOpen = false, error = null) }
    }

    fun onClearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun onConfirmRfid(code: String) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            val result = assignRfidTagUseCase(code, animalId)
            _uiState.update {
                if (result.isSuccess) it.copy(isSubmitting = false, isEditRfidSheetOpen = false, error = null)
                else it.copy(isSubmitting = false, error = result.exceptionOrNull()?.toUiText())
            }
        }
    }

    fun onRemoveRfidClick() {
        _uiState.update { it.copy(isRemoveRfidConfirmOpen = true) }
    }

    fun onDismissRemoveRfid() {
        _uiState.update { it.copy(isRemoveRfidConfirmOpen = false) }
    }

    fun onConfirmRemoveRfid() {
        viewModelScope.launch {
            val result = removeRfidTagUseCase(animalId)
            _uiState.update {
                if (result.isSuccess) it.copy(isRemoveRfidConfirmOpen = false, isEditRfidSheetOpen = false, error = null)
                else it.copy(isRemoveRfidConfirmOpen = false, error = result.exceptionOrNull()?.toUiText())
            }
        }
    }

    fun onEditTagsClick() {
        _uiState.update { it.copy(isEditTagsSheetOpen = true, error = null) }
    }

    fun onDismissEditTags() {
        _uiState.update { it.copy(isEditTagsSheetOpen = false, error = null) }
    }

    fun onConfirmEditTags(tags: AnimalTags) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = updateAnimalTagsUseCase(animalId, tags)
            _uiState.update {
                if (result.isSuccess) it.copy(isSubmitting = false, isEditTagsSheetOpen = false, error = null)
                else it.copy(isSubmitting = false, error = result.exceptionOrNull()?.toUiText())
            }
        }
    }

    // ---- herd / lifecycle -----------------------------------------------------------------

    fun onMoveHerdClick() {
        _uiState.update { it.copy(isMoveHerdSheetOpen = true) }
        availableHerdsJob?.cancel()
        availableHerdsJob = viewModelScope.launch {
            getHerdsUseCase().collect { herds ->
                _uiState.update { it.copy(availableHerds = herds) }
            }
        }
    }

    fun onDismissMoveHerd() {
        availableHerdsJob?.cancel()
        _uiState.update { it.copy(isMoveHerdSheetOpen = false) }
    }

    fun onHerdSelected(herdId: Long) {
        viewModelScope.launch {
            moveAnimalToHerdUseCase(animalId, herdId)
            availableHerdsJob?.cancel()
            _uiState.update { it.copy(isMoveHerdSheetOpen = false) }
        }
    }

    fun onExpireClick() {
        _uiState.update { it.copy(isExpireConfirmOpen = true) }
    }

    fun onDismissExpireConfirm() {
        _uiState.update { it.copy(isExpireConfirmOpen = false) }
    }

    fun onConfirmExpire() {
        viewModelScope.launch {
            expireAnimalUseCase(animalId)
            _uiState.update { it.copy(isExpireConfirmOpen = false) }
        }
    }

    fun onRestoreClick() {
        viewModelScope.launch { restoreAnimalUseCase(animalId) }
    }
}
