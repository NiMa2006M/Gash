package com.example.gash.feature.treatment

import com.example.gash.core.common.toDecimalOrNull
import com.example.gash.domain.model.Animal
import com.example.gash.domain.model.DiseaseType
import com.example.gash.domain.model.Herd
import com.example.gash.domain.model.Treatment
import com.example.gash.ui.helper.UiText
import com.example.gash.ui.helper.normalizedForSearch

enum class TreatmentPicker { HERD, DISEASE, TREATMENT }

data class TreatmentFormUiState(
    val isGroup: Boolean = false,

    val plaqueText: String = "",
    val isLookingUp: Boolean = false,
    val animal: Animal? = null,
    val plaqueError: UiText? = null,

    val herds: List<Herd> = emptyList(),
    val herdId: Long? = null,
    val herdName: String? = null,
    val herdAnimalCount: Int? = null,

    val diseases: List<DiseaseType> = emptyList(),
    val disease: DiseaseType? = null,
    val diseaseQuery: String = "",
    val diseaseError: UiText? = null,
    val diseasePendingArchive: DiseaseType? = null,

    val treatments: List<Treatment> = emptyList(),
    val treatment: Treatment? = null,
    val treatmentQuery: String = "",
    val treatmentError: UiText? = null,
    val dosageText: String = "",
    val durationText: String = "",
    val notes: String = "",
    val saveAsDefaults: Boolean = false,
    val treatmentPendingArchive: Treatment? = null,

    val picker: TreatmentPicker? = null,
    val isSubmitting: Boolean = false,
    val error: UiText? = null,
    val savedAnimalCount: Int? = null,
    val formVersion: Int = 0
) {
    val isTargetReady: Boolean
        get() = if (isGroup) herdId != null else animal != null

    val isDiseaseReady: Boolean get() = isTargetReady && disease != null

    val durationDays: Int? get() = durationText.toDecimalOrNull()?.toInt()?.takeIf { it > 0 }

    val isDurationValid: Boolean
        get() = durationText.isBlank() || durationDays != null

    val detailsChanged: Boolean
        get() {
            val saved = treatment ?: return false
            val duration = if (durationText.isBlank()) null else durationDays
            return dosageText.trim() != saved.dosageText.orEmpty() ||
                    duration != saved.durationDays ||
                    notes.trim() != saved.notes.orEmpty()
        }

    val canSave: Boolean
        get() = isDiseaseReady && treatment != null && isDurationValid && !isSubmitting &&
                (!isGroup || (herdAnimalCount ?: 0) > 0)

    val visibleDiseases: List<DiseaseType>
        get() {
            val query = diseaseQuery.normalizedForSearch()
            if (query.isEmpty()) return diseases
            return diseases.filter { it.name.normalizedForSearch().contains(query) }
        }
    val canAddDiseaseQuery: Boolean
        get() {
            val query = diseaseQuery.normalizedForSearch()
            return query.isNotEmpty() && diseases.none { it.name.normalizedForSearch() == query }
        }

    val visibleTreatments: List<Treatment>
        get() {
            val query = treatmentQuery.normalizedForSearch()
            if (query.isEmpty()) return treatments
            return treatments.filter { it.name.normalizedForSearch().contains(query) }
        }

    val canAddTreatmentQuery: Boolean
        get() {
            val query = treatmentQuery.normalizedForSearch()
            return query.isNotEmpty() && treatments.none { it.name.normalizedForSearch() == query }
        }
}