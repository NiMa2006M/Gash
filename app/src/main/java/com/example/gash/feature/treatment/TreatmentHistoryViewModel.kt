package com.example.gash.feature.treatment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gash.domain.model.TreatmentHistoryItem
import com.example.gash.domain.usecase.treatment.DeleteTreatmentOperationUseCase
import com.example.gash.domain.usecase.treatment.ObserveTreatmentHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TreatmentHistoryUiState(
    val isLoading: Boolean = true,
    val items: List<TreatmentHistoryItem> = emptyList(),
    val pendingDelete: TreatmentHistoryItem? = null
)

@HiltViewModel
class TreatmentHistoryViewModel @Inject constructor(
    observeTreatmentHistoryUseCase: ObserveTreatmentHistoryUseCase,
    private val deleteTreatmentOperationUseCase: DeleteTreatmentOperationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TreatmentHistoryUiState())
    val uiState: StateFlow<TreatmentHistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeTreatmentHistoryUseCase().collect { items ->
                _uiState.update { it.copy(isLoading = false, items = items) }
            }
        }
    }

    fun onDeleteClick(item: TreatmentHistoryItem) {
        _uiState.update { it.copy(pendingDelete = item) }
    }

    fun onDismissDelete() {
        _uiState.update { it.copy(pendingDelete = null) }
    }

    fun onConfirmDelete() {
        val item = _uiState.value.pendingDelete ?: return
        viewModelScope.launch {
            deleteTreatmentOperationUseCase(item.id)
            _uiState.update { it.copy(pendingDelete = null) }
        }
    }
}
