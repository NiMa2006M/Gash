package com.example.gash.feature.weight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gash.core.common.withAsciiDigits
import com.example.gash.core.common.DateParts
import com.example.gash.core.common.dateToMillisAtNoon
import com.example.gash.core.common.todayDateParts
import com.example.gash.domain.error.DomainError
import com.example.gash.domain.usecase.herd.GetHerdsUseCase
import com.example.gash.domain.usecase.weighing.ImportWeighingSessionUseCase
import com.example.gash.domain.usecase.weighing.ReadWeighingImportFileUseCase
import com.example.gash.ui.helper.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class WeighingImportViewModel @Inject constructor(
    getHerdsUseCase: GetHerdsUseCase,
    private val readFile: ReadWeighingImportFileUseCase,
    private val importSession: ImportWeighingSessionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeighingImportUiState())
    val uiState: StateFlow<WeighingImportUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getHerdsUseCase().collect { herds ->
                _uiState.update { state ->
                    state.copy(
                        herds = herds,
                        selectedHerdId = state.selectedHerdId?.takeIf { id -> herds.any { it.id == id } }
                    )
                }
            }
        }
    }

    fun onOpen(locale: Locale) {
        val today = todayDateParts(locale)
        _uiState.update {
            WeighingImportUiState(
                herds = it.herds,
                date = ImportDateFields(
                    year = today.year.toString(),
                    month = today.month.toString(),
                    day = today.day.toString()
                )
            )
        }
    }

    fun onFilePicked(uri: String) {
        if (_uiState.value.isReading || _uiState.value.isImporting) return
        _uiState.update { it.copy(isReading = true, error = null, sheet = null) }
        viewModelScope.launch {
            readFile(uri)
                .onSuccess { sheet -> _uiState.update { it.copy(sheet = sheet, isReading = false) } }
                .onFailure { e -> _uiState.update { it.copy(isReading = false, error = e.toUiText()) } }
        }
    }

    fun onHerdSelected(herdId: Long) {
        _uiState.update { it.copy(selectedHerdId = herdId, error = null) }
    }

    fun onDateChange(field: ImportDateField, raw: String) {
        val digits = raw.withAsciiDigits().filter { it.isDigit() }
        _uiState.update { state ->
            val date = when (field) {
                ImportDateField.YEAR -> state.date.copy(year = digits.take(4))
                ImportDateField.MONTH -> state.date.copy(month = digits.take(2))
                ImportDateField.DAY -> state.date.copy(day = digits.take(2))
            }
            state.copy(date = date, error = null)
        }
    }

    fun onImportClick(locale: Locale) {
        val state = _uiState.value
        val sheet = state.sheet ?: return
        val herdId = state.selectedHerdId ?: return
        if (!state.canImport) return

        val millis = resolveDate(state.date, locale)
        if (millis == null) {
            _uiState.update { it.copy(error = DomainError.InvalidImportDate.toUiText()) }
            return
        }

        _uiState.update { it.copy(isImporting = true, error = null) }
        viewModelScope.launch {
            importSession(herdId, millis, sheet.rows)
                .onSuccess { result -> _uiState.update { it.copy(isImporting = false, result = result) } }
                .onFailure { e -> _uiState.update { it.copy(isImporting = false, error = e.toUiText()) } }
        }
    }

    private fun resolveDate(fields: ImportDateFields, locale: Locale): Long? {
        val year = fields.year.toIntOrNull() ?: return null
        val month = fields.month.toIntOrNull() ?: return null
        val day = fields.day.toIntOrNull() ?: return null
        if (year < MIN_YEAR) return null
        val millis = dateToMillisAtNoon(DateParts(year, month, day), locale) ?: return null
        val startOfDay = millis - HALF_DAY_MILLIS
        return millis.takeIf { startOfDay <= System.currentTimeMillis() }
    }

    private companion object {
        const val HALF_DAY_MILLIS = 12L * 60 * 60 * 1000
        const val MIN_YEAR = 1000
    }
}
