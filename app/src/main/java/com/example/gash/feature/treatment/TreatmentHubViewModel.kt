package com.example.gash.feature.treatment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gash.domain.model.DiseaseSeed
import com.example.gash.domain.usecase.treatment.ObserveTreatmentHistoryUseCase
import com.example.gash.domain.usecase.treatment.SeedTreatmentDefaultsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TreatmentHubViewModel @Inject constructor(
    private val seedTreatmentDefaultsUseCase: SeedTreatmentDefaultsUseCase,
    observeTreatmentHistoryUseCase: ObserveTreatmentHistoryUseCase
) : ViewModel() {

    private var seeded = false

    val historyCount: StateFlow<Int> = observeTreatmentHistoryUseCase()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun seedDefaults(seeds: List<DiseaseSeed>) {
        if (seeded) return
        seeded = true
        viewModelScope.launch { seedTreatmentDefaultsUseCase(seeds) }
    }
}
