package com.example.gash.feature.treatment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.gash.core.common.toAsciiDigits
import com.example.gash.core.navigation.GashRoute
import com.example.gash.domain.model.DiseaseType
import com.example.gash.domain.model.Treatment
import com.example.gash.domain.model.TreatmentKind
import com.example.gash.domain.model.TreatmentRequest
import com.example.gash.domain.usecase.herd.GetHerdsUseCase
import com.example.gash.domain.usecase.treatment.AddDiseaseTypeUseCase
import com.example.gash.domain.usecase.treatment.AddTreatmentUseCase
import com.example.gash.domain.usecase.treatment.ArchiveDiseaseTypeUseCase
import com.example.gash.domain.usecase.treatment.ArchiveTreatmentUseCase
import com.example.gash.domain.usecase.treatment.FindAnimalByPlaqueUseCase
import com.example.gash.domain.usecase.treatment.ObserveDiseaseTypesUseCase
import com.example.gash.domain.usecase.treatment.ObserveTreatmentsUseCase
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
    observeTreatmentsUseCase: ObserveTreatmentsUseCase,
    private val findAnimalByPlaqueUseCase: FindAnimalByPlaqueUseCase,
    private val addDiseaseTypeUseCase: AddDiseaseTypeUseCase,
    private val addTreatmentUseCase: AddTreatmentUseCase,
    private val archiveDiseaseTypeUseCase: ArchiveDiseaseTypeUseCase,
    private val archiveTreatmentUseCase: ArchiveTreatmentUseCase,
    private val recordTreatmentUseCase: RecordTreatmentUseCase
) : ViewModel() {

    private val isGroup: Boolean = savedStateHandle.toRoute<GashRoute.TreatmentForm>().isGroup

    private val _uiState = MutableStateFlow(TreatmentFormUiState(isGroup = isGroup))
    val uiState: StateFlow<TreatmentFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getHerdsUseCase().collect { herds ->
                _uiState.update { state ->
                    val herd = herds.firstOrNull { it.id == state.herdId }
                    state.copy(
                        herds = herds,
                        herdName = state.herdName ?: herd?.name,
                        herdAnimalCount = herd?.animalCount ?: state.herdAnimalCount
                    )
                }
            }
        }
        viewModelScope.launch {
            observeDiseaseTypesUseCase().collect { list ->
                _uiState.update { state ->
                    val selected = state.disease
                    if (selected != null && list.none { it.id == selected.id }) {
                        state.copy(
                            diseases = list,
                            disease = null,
                            treatments = emptyList(),
                            treatment = null,
                            dosageText = "",
                            durationText = "",
                            notes = "",
                            saveAsDefaults = false
                        )
                    } else {
                        state.copy(diseases = list)
                    }
                }
            }
        }
        viewModelScope.launch {
            _uiState
                .map { it.disease?.id }
                .distinctUntilChanged()
                .flatMapLatest { id ->
                    if (id == null) flowOf(emptyList())
                    else observeTreatmentsUseCase(id)
                }
                .collect { list ->
                    _uiState.update { state ->
                        val selected = state.treatment
                        when {
                            selected == null -> state.copy(treatments = list)
                            list.none { it.id == selected.id } -> state.copy(
                                treatments = list,
                                treatment = null,
                                dosageText = "",
                                durationText = "",
                                notes = "",
                                saveAsDefaults = false
                            )
                            else -> state.copy(treatments = list)
                        }
                    }
                }
        }
    }


    fun onPlaqueChange(text: String) {
        val value = text.toAsciiDigits()
        _uiState.update {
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
        _uiState.update {
            it.copy(
                picker = picker,
                diseaseQuery = "",
                diseaseError = null,
                treatmentQuery = "",
                treatmentError = null
            )
        }
    }

    fun onDismissPicker() {
        _uiState.update {
            it.copy(
                picker = null,
                diseaseQuery = "",
                diseaseError = null,
                treatmentQuery = "",
                treatmentError = null
            )
        }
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
                diseaseQuery = "",
                diseaseError = null,
                treatments = emptyList(),
                treatment = null,
                treatmentQuery = "",
                treatmentError = null,
                dosageText = "",
                durationText = "",
                notes = "",
                saveAsDefaults = false
            )
        }
    }

    fun onDiseaseQueryChange(text: String) {
        _uiState.update { it.copy(diseaseQuery = text, diseaseError = null) }
    }

    fun onAddDisease() {
        val name = _uiState.value.diseaseQuery
        viewModelScope.launch {
            val result = addDiseaseTypeUseCase(name)
            val disease = result.getOrNull()
            if (disease != null) selectDisease(disease)
            else _uiState.update { it.copy(diseaseError = result.exceptionOrNull()?.toUiText()) }
        }
    }

    fun onArchiveDiseaseClick(disease: DiseaseType) {
        _uiState.update { it.copy(diseasePendingArchive = disease) }
    }

    fun onDismissArchiveDisease() {
        _uiState.update { it.copy(diseasePendingArchive = null) }
    }

    fun onConfirmArchiveDisease() {
        val disease = _uiState.value.diseasePendingArchive ?: return
        viewModelScope.launch {
            archiveDiseaseTypeUseCase(disease.id)
            _uiState.update { it.copy(diseasePendingArchive = null) }
        }
    }

    // ---- step 4: treatment ----------------------------------------------------------------
    fun onTreatmentSelected(treatmentId: Long) {
        val treatment = _uiState.value.treatments.firstOrNull { it.id == treatmentId } ?: return
        selectTreatment(treatment)
    }

    private fun selectTreatment(treatment: Treatment) {
        _uiState.update { state ->
            state.copy(
                treatment = treatment,
                picker = null,
                treatmentQuery = "",
                treatmentError = null,
                dosageText = treatment.dosageText.orEmpty(),
                durationText = treatment.durationDays?.toString().orEmpty(),
                notes = treatment.notes.orEmpty(),
                saveAsDefaults = false
            )
        }
    }

    fun onTreatmentQueryChange(text: String) {
        _uiState.update { it.copy(treatmentQuery = text, treatmentError = null) }
    }

    fun onAddTreatment() {
        val state = _uiState.value
        val diseaseId = state.disease?.id ?: return
        val name = state.treatmentQuery
        viewModelScope.launch {
            val result = addTreatmentUseCase(diseaseId, name)
            val treatment = result.getOrNull()
            if (treatment != null) selectTreatment(treatment)
            else _uiState.update { it.copy(treatmentError = result.exceptionOrNull()?.toUiText()) }
        }
    }

    fun onDosageChange(text: String) = _uiState.update { it.copy(dosageText = text, error = null) }
    fun onDurationChange(text: String) = _uiState.update { it.copy(durationText = text.toAsciiDigits(), error = null) }
    fun onNotesChange(text: String) = _uiState.update { it.copy(notes = text, error = null) }

    fun onSaveAsDefaultsChange(value: Boolean) {
        _uiState.update { it.copy(saveAsDefaults = value) }
    }

    fun onArchiveTreatmentClick(treatment: Treatment) {
        _uiState.update { it.copy(treatmentPendingArchive = treatment) }
    }

    fun onDismissArchiveTreatment() {
        _uiState.update { it.copy(treatmentPendingArchive = null) }
    }

    fun onConfirmArchiveTreatment() {
        val treatment = _uiState.value.treatmentPendingArchive ?: return
        viewModelScope.launch {
            archiveTreatmentUseCase(treatment.id)
            _uiState.update { it.copy(treatmentPendingArchive = null) }
        }
    }

    // ---- save -----------------------------------------------------------------------------

    fun onSave() {
        val state = _uiState.value
        val disease = state.disease ?: return
        val treatment = state.treatment ?: return
        if (!state.canSave) return

        val request = TreatmentRequest(
            kind = if (isGroup) TreatmentKind.GROUP else TreatmentKind.INDIVIDUAL,
            animalId = state.animal?.id,
            plaque = state.plaqueText.ifBlank { null },
            herdId = state.herdId,
            herdName = state.herdName,
            diseaseTypeId = disease.id,
            diseaseName = disease.name,
            treatmentId = treatment.id,
            treatmentName = treatment.name,
            dosageText = state.dosageText.ifBlank { null },
            durationDays = if (state.durationText.isBlank()) null else state.durationDays,
            notes = state.notes.ifBlank { null },
            saveAsDefaults = state.saveAsDefaults && state.detailsChanged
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
        val current = _uiState.value
        _uiState.value = TreatmentFormUiState(
            isGroup = isGroup,
            herds = current.herds,
            diseases = current.diseases,
            formVersion = current.formVersion + 1
        )
    }
}