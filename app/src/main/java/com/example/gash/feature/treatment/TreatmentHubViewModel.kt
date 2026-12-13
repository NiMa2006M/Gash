package com.example.gash.feature.treatment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gash.domain.model.DiseaseSeed
import com.example.gash.domain.usecase.treatment.SeedTreatmentDefaultsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TreatmentHubViewModel @Inject constructor(
    private val seedTreatmentDefaultsUseCase: SeedTreatmentDefaultsUseCase
) : ViewModel() {

    private var seeded = false

    fun seedDefaults(seeds: List<DiseaseSeed>) {
        if (seeded) return
        seeded = true
        viewModelScope.launch { seedTreatmentDefaultsUseCase(seeds) }
    }
}
