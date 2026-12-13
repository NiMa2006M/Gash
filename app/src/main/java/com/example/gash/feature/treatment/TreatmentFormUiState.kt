package com.example.gash.feature.treatment

import com.example.gash.core.common.toDecimalOrNull
import com.example.gash.domain.model.Animal
import com.example.gash.domain.model.DiseaseType
import com.example.gash.domain.model.Herd
import com.example.gash.domain.model.TreatmentDetails
import com.example.gash.domain.model.TreatmentProtocol
import com.example.gash.ui.helper.UiText

enum class TreatmentPicker { HERD, DISEASE }

data class TreatmentFormUiState(
    val isGroup: Boolean = false,

    // plate number (individual)
    val plaqueText: String = "",
    val isLookingUp: Boolean = false,
    val animal: Animal? = null,
    val plaqueError: UiText? = null,

    // group name
    val herds: List<Herd> = emptyList(),
    val herdId: Long? = null,
    val herdName: String? = null,
    val herdAnimalCount: Int? = null,

    // disease
    val diseases: List<DiseaseType> = emptyList(),
    val disease: DiseaseType? = null,
    val newDiseaseText: String = "",
    val diseaseError: UiText? = null,

    // treatment
    val protocols: List<TreatmentProtocol> = emptyList(),
    val selectedProtocolId: Long? = null,
    val treatmentName: String = "",
    val dosageText: String = "",
    val durationText: String = "",
    val notes: String = "",
    val saveAsProtocol: Boolean = false,
    val protocolPendingArchive: TreatmentProtocol? = null,

    val picker: TreatmentPicker? = null,
    val isSubmitting: Boolean = false,
    val error: UiText? = null,
    val savedAnimalCount: Int? = null
) {
    val isTargetReady: Boolean
        get() = if (isGroup) herdId != null else animal != null

    val isDiseaseReady: Boolean get() = isTargetReady && disease != null

    val durationDays: Int? get() = durationText.toDecimalOrNull()?.toInt()?.takeIf { it > 0 }

    val isDurationValid: Boolean
        get() = durationText.isBlank() || durationDays != null

    val canSave: Boolean
        get() = isDiseaseReady && treatmentName.isNotBlank() && isDurationValid && !isSubmitting &&
                (!isGroup || (herdAnimalCount ?: 0) > 0)

    val details: TreatmentDetails
        get() = TreatmentDetails(
            name = treatmentName,
            dosageText = dosageText.ifBlank { null },
            durationDays = if (durationText.isBlank()) null else durationDays,
            notes = notes.ifBlank { null }
        )

    val selectedProtocol: TreatmentProtocol? get() = protocols.firstOrNull { it.id == selectedProtocolId }
}
