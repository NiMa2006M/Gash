package com.example.gash.feature.herd

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.gash.core.navigation.GashRoute
import com.example.gash.domain.model.Animal
import com.example.gash.domain.model.AnimalTags
import com.example.gash.domain.usecase.animal.GetAnimalsUseCase
import com.example.gash.domain.usecase.animal.GetUnassignedAnimalsUseCase
import com.example.gash.domain.usecase.animal.MoveAnimalToHerdUseCase
import com.example.gash.domain.usecase.animal.RegisterAnimalUseCase
import com.example.gash.domain.usecase.herd.ObserveHerdUseCase
import com.example.gash.domain.usecase.settings.ObserveTagSettingsUseCase
import com.example.gash.ui.helper.normalizedForSearch
import com.example.gash.ui.helper.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.gash.R
import com.example.gash.ui.helper.UiText

@HiltViewModel
class HerdDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeHerdUseCase: ObserveHerdUseCase,
    observeTagSettingsUseCase: ObserveTagSettingsUseCase,
    getAnimalsUseCase: GetAnimalsUseCase,
    private val getUnassignedAnimalsUseCase: GetUnassignedAnimalsUseCase,
    private val moveAnimalToHerdUseCase: MoveAnimalToHerdUseCase,
    private val registerAnimalUseCase: RegisterAnimalUseCase,
) : ViewModel() {

    private val herdId: Long = savedStateHandle.toRoute<GashRoute.HerdDetail>().herdId

    private val _uiState = MutableStateFlow(HerdDetailUiState())
    val uiState: StateFlow<HerdDetailUiState> = _uiState.asStateFlow()

    private val searchQuery = MutableStateFlow("")

    private var unassignedJob: Job? = null
    private var feedbackCounter = 0L

    init {
        viewModelScope.launch {
            observeHerdUseCase(herdId).collect { herd ->
                _uiState.update { it.copy(herd = herd) }
            }
        }

        viewModelScope.launch {
            combine(getAnimalsUseCase(herdId), searchQuery) { animals, query ->
                animals to query
            }.collect { (animals, query) ->
                _uiState.update {
                    it.copy(
                        animals = animals,
                        searchQuery = query,
                        filteredAnimals = filterAnimals(animals, query)
                    )
                }
            }
        }
        viewModelScope.launch {
            observeTagSettingsUseCase().collect { settings ->
                _uiState.update { it.copy(enabledTags = settings.enabledTags) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
        _uiState.update { it.copy(searchQuery = query) }
    }

    private fun filterAnimals(animals: List<Animal>, query: String): List<Animal> {
        val normalizedQuery = query.normalizedForSearch()
        if (normalizedQuery.isEmpty()) return animals
        return animals.filter { animal ->
            animal.id.toString().contains(normalizedQuery) ||
                    animal.activeRfidCode.containsNormalized(normalizedQuery) ||
                    animal.tag1.containsNormalized(normalizedQuery) ||
                    animal.tag2.containsNormalized(normalizedQuery) ||
                    animal.tag3.containsNormalized(normalizedQuery)
        }
    }

    private fun String?.containsNormalized(normalizedQuery: String): Boolean =
        this?.normalizedForSearch()?.contains(normalizedQuery) == true

    fun onAddClick() {
        _uiState.update {
            it.copy(
                addSheetMode = AddAnimalMode.ChooseMethod,
            )
        }
    }
    fun onDismissAddSheet() {
        unassignedJob?.cancel()
        unassignedJob = null
        _uiState.update {
            it.copy(
                addSheetMode = null,
                selectedUnassignedIds = emptySet(),
                unassignedAnimals = emptyList(),
            )
        }
    }

    fun onPickExistingSelected() {
        _uiState.update {
            it.copy(
                addSheetMode = AddAnimalMode.PickExisting,
            )
        }

        unassignedJob?.cancel()
        unassignedJob = viewModelScope.launch {
            getUnassignedAnimalsUseCase().collect { animals ->
                _uiState.update { it.copy(unassignedAnimals = animals) }
            }
        }
    }

    fun onToggleUnassignedSelection(animalId: Long) {
        _uiState.update { state ->
            val newSelection = if (animalId in state.selectedUnassignedIds) {
                state.selectedUnassignedIds - animalId
            } else {
                state.selectedUnassignedIds + animalId
            }
            state.copy(selectedUnassignedIds = newSelection)
        }
    }

    fun onConfirmAddExisting() {
        val ids = _uiState.value.selectedUnassignedIds
        if (ids.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            ids.forEach { animalId -> moveAnimalToHerdUseCase(animalId, herdId) }
            unassignedJob?.cancel()
            unassignedJob = null
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    addSheetMode = null,
                    selectedUnassignedIds = emptySet(),
                    unassignedAnimals = emptyList()
                )
            }
        }
    }

    fun onRemoveAnimalFromHerd(animalId: Long) {
        viewModelScope.launch {
            moveAnimalToHerdUseCase(
                animalId = animalId,
                newHerdId = null
            )
        }
    }

    fun onRegisterNewSelected() {
        _uiState.update {
            it.copy(
                addSheetMode = AddAnimalMode.RegisterNew,
                registeredCount = 0,
                registerFeedback = null,
            )
        }
    }

    fun onClearRegisterFeedback() {
        if (_uiState.value.registerFeedback != null) {
            _uiState.update { it.copy(registerFeedback = null) }
        }
    }

    fun onConfirmRegisterNew(rfidCode: String?, tags: AnimalTags) {
        val code = rfidCode?.trim()?.takeIf { it.isNotEmpty() }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = registerAnimalUseCase(herdId, code, tags)
            val id = ++feedbackCounter
            _uiState.update { state ->
                if (result.isSuccess) {
                    state.copy(
                        isSubmitting = false,
                        registeredCount = state.registeredCount + 1,
                        registerFeedback = RegisterNewFeedback.Success(id, code)
                    )
                } else {
                    state.copy(
                        isSubmitting = false,
                        registerFeedback = RegisterNewFeedback.Failure(
                            id = id,
                            rfidCode = code,
                            message = result.exceptionOrNull()?.toUiText()
                                ?: UiText.StringResource(R.string.common_error_unknown)
                        )
                    )
                }
            }
        }
    }
}