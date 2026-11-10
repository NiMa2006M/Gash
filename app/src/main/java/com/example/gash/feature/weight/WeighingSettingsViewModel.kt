package com.example.gash.feature.weight

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gash.core.log.CommandLogger
import com.example.gash.domain.model.WeighingSettings
import com.example.gash.domain.usecase.weighing.ObserveWeighingSettingsUseCase
import com.example.gash.domain.usecase.weighing.SaveWeighingSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import javax.inject.Inject

@HiltViewModel
class WeighingSettingsViewModel @Inject constructor(
    private val observeSettings: ObserveWeighingSettingsUseCase,
    private val saveSettings: SaveWeighingSettingsUseCase,
    private val logger: CommandLogger
) : ViewModel() {

    val settings: StateFlow<WeighingSettings> = observeSettings()
        .stateIn(viewModelScope, SharingStarted.Eagerly, WeighingSettings.DEFAULT)

    private val mutex = Mutex()

    fun update(transform: (WeighingSettings) -> WeighingSettings) {
        viewModelScope.launch {
            mutex.withLock {
                val current = observeSettings().first()
                saveSettings(transform(current))
            }
        }
    }

    fun resetToDefaults() {
        viewModelScope.launch { mutex.withLock { saveSettings(WeighingSettings.DEFAULT) } }
    }

    // for test; must be called in background ...
    fun exportLog(): File? = logger.exportSnapshot()
}
