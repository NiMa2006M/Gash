package com.example.gash.feature.treatment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.gash.core.common.toAsciiDigits
import com.example.gash.core.navigation.GashRoute
import com.example.gash.domain.model.DiseaseType
import com.example.gash.domain.model.TreatmentKind
import com.example.gash.domain.model.TreatmentProtocol
import com.example.gash.domain.model.TreatmentRequest
import com.example.gash.domain.usecase.herd.GetHerdsUseCase
import com.example.gash.domain.usecase.treatment.AddDiseaseTypeUseCase
import com.example.gash.domain.usecase.treatment.ArchiveTreatmentProtocolUseCase
import com.example.gash.domain.usecase.treatment.FindAnimalByPlaqueUseCase
import com.example.gash.domain.usecase.treatment.ObserveDiseaseTypesUseCase
import com.example.gash.domain.usecase.treatment.ObserveTreatmentProtocolsUseCase
import com.example.gash.domain.usecase.treatment.RecordTreatmentUseCase
import com.example.gash.ui.helper.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TreatmentFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getHerdsUseCase: GetHerdsUseCase,
    observeDiseaseTypesUseCase: ObserveDiseaseTypesUseCase,
    observeTreatmentProtocolsUseCase: ObserveTreatmentProtocolsUseCase,
    private val findAnimalByPlaqueUseCase: FindAnimalByPlaqueUseCase,
    private val addDiseaseTypeUseCase: AddDiseaseTypeUseCase,
    private val archiveTreatmentProtocolUseCase: ArchiveTreatmentProtocolUseCase,
    private val recordTreatmentUseCase: RecordTreatmentUseCase
) : ViewModel() {

    private val isGroup: Boolean = savedStateHandle.toRoute<GashRoute.TreatmentForm>().isGroup

    private val _uiState = MutableStateFlow(TreatmentFormUiState(isGroup = isGroup))
    val uiState: StateFlow<TreatmentFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getHerdsUseCase().collect { herds ->
                _uiState.update { state ->
                    // Keep the animal count of the chosen herd in step with the list.
                    val count = herds.firstOrNull { it.id == state.herdId }?.animalCount
                    state.copy(herds = herds, herdAnimalCount = count ?: state.herdAnimalCount)
                }
            }
        }
        viewModelScope.launch {
            observeDiseaseTypesUseCase().collect { list ->
                _uiState.update { it.copy(diseases = list) }
            }
        }
        viewModelScope.launch {
            _uiState
                .map { it.disease?.id }
                .distinctUntilChanged()
                .flatMapLatest { id ->
                    if (id == null) flowOf(emptyList())
                    else observeTreatmentProtocolsUseCase(id)
                }
                .collect { list ->
                    _uiState.update { state ->
                        val stillThere = state.selectedProtocolId?.let { id -> list.any { it.id == id } } ?: false
                        state.copy(
                            protocols = list,
                            selectedProtocolId = if (stillThere) state.selectedProtocolId else null
                        )
                    }
                }
        }
    }

    // ---- step 1: plate number / group -----------------------------------------------------

    fun onPlaqueChange(text: String) {
        val value = text.toAsciiDigits()
        _uiState.update {
            // Typing again after a match means the farmer is looking for a different animal.
            if (value == it.plaqueText) it
            else it.copy(plaqueText = value, animal = null, plaqueError = null, herdId = null, herdName = null)
        }
    }

    fun onFindAnimal() {
        val state = _uiState.value
        if (state.isLookingUp || state.plaqueText.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLookingUp = true, plaqueError = null) }
            val result = findAnimalByPlaqueUseCase(state.plaqueText)
            _uiState.update { current ->
                val animal = result.getOrNull()
                if (animal == null) {
                    current.copy(
                        isLookingUp = false,
                        animal = null,
                        plaqueError = result.exceptionOrNull()?.toUiText()
                    )
                } else {
                    val herd = current.herds.firstOrNull { it.id == animal.herdId }
                    current.copy(
                        isLookingUp = false,
                        animal = animal,
                        plaqueError = null,
                        herdId = animal.herdId,
                        herdName = herd?.name,
                        herdAnimalCount = herd?.animalCount
                    )
                }
            }
        }
    }

    fun onOpenPicker(picker: TreatmentPicker) {
        _uiState.update { it.copy(picker = picker, diseaseError = null, newDiseaseText = "") }
    }

    fun onDismissPicker() {
        _uiState.update { it.copy(picker = null, diseaseError = null, newDiseaseText = "") }
    }

    fun onHerdSelected(herdId: Long?, herdName: String?) {
        _uiState.update { state ->
            val count = state.herds.firstOrNull { it.id == herdId }?.animalCount
            state.copy(herdId = herdId, herdName = herdName, herdAnimalCount = count, picker = null)
        }
    }

    // ---- step 3: disease ------------------------------------------------------------------

    fun onDiseaseSelected(diseaseId: Long) {
        val disease = _uiState.value.diseases.firstOrNull { it.id == diseaseId } ?: return
        selectDisease(disease)
    }

    private fun selectDisease(disease: DiseaseType) {
        _uiState.update { state ->
            if (state.disease?.id == disease.id) state.copy(picker = null)
            else state.copy(
                disease = disease,
                picker = null,
                protocols = emptyList(),
                selectedProtocolId = null,
                treatmentName = "",
                dosageText = "",
                durationText = "",
                notes = "",
                saveAsProtocol = false
            )
        }
    }

    fun onNewDiseaseChange(text: String) {
        _uiState.update { it.copy(newDiseaseText = text, diseaseError = null) }
    }

    fun onAddDisease() {
        val name = _uiState.value.newDiseaseText
        viewModelScope.launch {
            val result = addDiseaseTypeUseCase(name)
            val disease = result.getOrNull()
            if (disease != null) {
                selectDisease(disease)
                _uiState.update { it.copy(newDiseaseText = "", diseaseError = null) }
            } else {
                _uiState.update { it.copy(diseaseError = result.exceptionOrNull()?.toUiText()) }
            }
        }
    }

    // ---- step 4: treatment ----------------------------------------------------------------

    fun onProtocolSelected(protocol: TreatmentProtocol?) {
        _uiState.update { state ->
            if (protocol == null) {
                state.copy(
                    selectedProtocolId = null,
                    treatmentName = "",
                    dosageText = "",
                    durationText = "",
                    notes = "",
                    saveAsProtocol = false
                )
            } else {
                state.copy(
                    selectedProtocolId = protocol.id,
                    treatmentName = protocol.name,
                    dosageText = protocol.dosageText.orEmpty(),
                    durationText = protocol.durationDays?.toString().orEmpty(),
                    notes = protocol.notes.orEmpty(),
                    saveAsProtocol = false
                )
            }
        }
    }

    // Editing a field turns a picked protocol into a custom treatment.
    fun onTreatmentNameChange(text: String) = editField { it.copy(treatmentName = text) }
    fun onDosageChange(text: String) = editField { it.copy(dosageText = text) }
    fun onDurationChange(text: String) = editField { it.copy(durationText = text.toAsciiDigits()) }
    fun onNotesChange(text: String) = editField { it.copy(notes = text) }

    private fun editField(change: (TreatmentFormUiState) -> TreatmentFormUiState) {
        _uiState.update { state -> change(state).copy(selectedProtocolId = null, error = null) }
    }

    fun onSaveAsProtocolChange(value: Boolean) {
        _uiState.update { it.copy(saveAsProtocol = value) }
    }

    fun onArchiveProtocolClick() {
        _uiState.update { it.copy(protocolPendingArchive = it.selectedProtocol) }
    }

    fun onDismissArchiveProtocol() {
        _uiState.update { it.copy(protocolPendingArchive = null) }
    }

    fun onConfirmArchiveProtocol() {
        val protocol = _uiState.value.protocolPendingArchive ?: return
        viewModelScope.launch {
            archiveTreatmentProtocolUseCase(protocol.id)
            _uiState.update {
                it.copy(
                    protocolPendingArchive = null,
                    selectedProtocolId = null,
                    treatmentName = "",
                    dosageText = "",
                    durationText = "",
                    notes = ""
                )
            }
        }
    }

    // ---- save -----------------------------------------------------------------------------

    fun onSave() {
        val state = _uiState.value
        val disease = state.disease ?: return
        if (!state.canSave) return

        val request = TreatmentRequest(
            kind = if (isGroup) TreatmentKind.GROUP else TreatmentKind.INDIVIDUAL,
            animalId = state.animal?.id,
            plaque = state.plaqueText.ifBlank { null },
            herdId = state.herdId,
            herdName = state.herdName,
            diseaseTypeId = disease.id,
            protocolId = state.selectedProtocolId,
            details = state.details,
            saveAsProtocol = state.saveAsProtocol && state.selectedProtocolId == null
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            val result = recordTreatmentUseCase(request)
            _uiState.update {
                val saved = result.getOrNull()
                if (saved != null) it.copy(isSubmitting = false, savedAnimalCount = saved.animalCount)
                else it.copy(isSubmitting = false, error = result.exceptionOrNull()?.toUiText())
            }
        }
    }

    fun onRecordAnother() {
        _uiState.value = TreatmentFormUiState(
            isGroup = isGroup,
            herds = _uiState.value.herds,
            diseases = _uiState.value.diseases
        )
    }
}
