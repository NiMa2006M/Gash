package com.example.gash.feature.treatment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gash.domain.model.TreatmentAnimal
import com.example.gash.domain.model.TreatmentHistoryItem
import com.example.gash.domain.model.TreatmentKind
import com.example.gash.domain.usecase.treatment.DeleteTreatmentOperationUseCase
import com.example.gash.domain.usecase.treatment.ObserveTreatmentAnimalsUseCase
import com.example.gash.domain.usecase.treatment.ObserveTreatmentHistoryUseCase
import com.example.gash.ui.helper.normalizedForSearch
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TreatmentHistoryUiState(
    val isLoading: Boolean = true,
    val items: List<TreatmentHistoryItem> = emptyList(),
    val query: String = "",
    val kindFilter: TreatmentKind? = null,
    val selected: TreatmentHistoryItem? = null,
    val selectedAnimals: List<TreatmentAnimal> = emptyList(),
    val pendingDelete: TreatmentHistoryItem? = null
) {
    val visibleItems: List<TreatmentHistoryItem>
        get() {
            val q = query.normalizedForSearch()
            return items.filter { item ->
                (kindFilter == null || item.kind == kindFilter) &&
                        (q.isEmpty() || listOfNotNull(
                            item.diseaseName,
                            item.treatmentName,
                            item.herdName,
                            item.firstPlaque
                        ).any { it.normalizedForSearch().contains(q) })
            }
        }

    val isFiltering: Boolean get() = query.isNotBlank() || kindFilter != null
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TreatmentHistoryViewModel @Inject constructor(
    observeTreatmentHistoryUseCase: ObserveTreatmentHistoryUseCase,
    observeTreatmentAnimalsUseCase: ObserveTreatmentAnimalsUseCase,
    private val deleteTreatmentOperationUseCase: DeleteTreatmentOperationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TreatmentHistoryUiState())
    val uiState: StateFlow<TreatmentHistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeTreatmentHistoryUseCase().collect { items ->
                _uiState.update { state ->
                    // Keep the open detail in step with the list (it disappears when deleted).
                    val selected = state.selected?.let { open -> items.firstOrNull { it.id == open.id } }
                    state.copy(isLoading = false, items = items, selected = selected)
                }
            }
        }
        viewModelScope.launch {
            _uiState
                .map { it.selected?.id }
                .distinctUntilChanged()
                .flatMapLatest { id ->
                    if (id == null) flowOf(emptyList()) else observeTreatmentAnimalsUseCase(id)
                }
                .collect { animals -> _uiState.update { it.copy(selectedAnimals = animals) } }
        }
    }

    fun onQueryChange(text: String) = _uiState.update { it.copy(query = text) }

    fun onKindFilterChange(kind: TreatmentKind?) = _uiState.update { it.copy(kindFilter = kind) }

    fun onItemClick(item: TreatmentHistoryItem) = _uiState.update { it.copy(selected = item) }

    fun onDismissDetail() = _uiState.update { it.copy(selected = null, selectedAnimals = emptyList()) }

    fun onDeleteClick(item: TreatmentHistoryItem) = _uiState.update { it.copy(pendingDelete = item) }

    fun onDismissDelete() = _uiState.update { it.copy(pendingDelete = null) }

    fun onConfirmDelete() {
        val item = _uiState.value.pendingDelete ?: return
        viewModelScope.launch {
            deleteTreatmentOperationUseCase(item.id)
            _uiState.update { it.copy(pendingDelete = null) }
        }
    }
}
