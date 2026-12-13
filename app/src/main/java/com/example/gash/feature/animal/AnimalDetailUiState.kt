package com.example.gash.feature.animal

import com.example.gash.domain.model.Animal
import com.example.gash.domain.model.AnimalTreatment
import com.example.gash.domain.model.AnimalVaccination
import com.example.gash.domain.model.Herd
import com.example.gash.domain.model.RfidTagAssignment
import com.example.gash.domain.model.TagConfig
import com.example.gash.domain.model.WeightEntry
import com.example.gash.domain.model.WeightRecord
import com.example.gash.domain.model.WeightSummary
import com.example.gash.domain.model.toWeightEntries
import com.example.gash.ui.helper.UiText

data class AnimalDetailUiState(
    val animal: Animal? = null,
    val herd: Herd? = null,
    val weightHistory: List<WeightRecord> = emptyList(),
    val vaccinations: List<AnimalVaccination> = emptyList(),
    val treatments: List<AnimalTreatment> = emptyList(),
    val rfidHistory: List<RfidTagAssignment> = emptyList(),
    val isMoveHerdSheetOpen: Boolean = false,
    val availableHerds: List<Herd> = emptyList(),
    val isRecordWeightSheetOpen: Boolean = false,
    val weightPendingDelete: WeightRecord? = null,
    val isExpireConfirmOpen: Boolean = false,
    val isEditRfidSheetOpen: Boolean = false,
    val isRemoveRfidConfirmOpen: Boolean = false,
    val error: UiText? = null,
    val isSubmitting: Boolean = false,
    val enabledTags: List<TagConfig> = emptyList(),
    val isEditTagsSheetOpen: Boolean = false
) {
    val weightSummary: WeightSummary get() = WeightSummary.from(weightHistory)
    val weightEntries: List<WeightEntry> get() = weightHistory.toWeightEntries()
}
