package com.example.gash.feature.treatment

import com.example.gash.domain.model.DiseaseType
import com.example.gash.domain.model.Treatment

class TreatmentFormActions(
    val onBack: () -> Unit,
    val onPlaqueChange: (String) -> Unit,
    val onFindAnimal: () -> Unit,
    val onOpenPicker: (TreatmentPicker) -> Unit,
    val onDismissPicker: () -> Unit,
    val onHerdSelected: (Long?, String?) -> Unit,
    val onDiseaseSelected: (Long) -> Unit,
    val onDiseaseQueryChange: (String) -> Unit,
    val onAddDisease: () -> Unit,
    val onArchiveDiseaseClick: (DiseaseType) -> Unit,
    val onDismissArchiveDisease: () -> Unit,
    val onConfirmArchiveDisease: () -> Unit,
    val onTreatmentSelected: (Long) -> Unit,
    val onTreatmentQueryChange: (String) -> Unit,
    val onAddTreatment: () -> Unit,
    val onDosageChange: (String) -> Unit,
    val onDurationChange: (String) -> Unit,
    val onNotesChange: (String) -> Unit,
    val onSaveAsDefaultsChange: (Boolean) -> Unit,
    val onArchiveTreatmentClick: (Treatment) -> Unit,
    val onDismissArchiveTreatment: () -> Unit,
    val onConfirmArchiveTreatment: () -> Unit,
    val onSave: () -> Unit,
    val onRecordAnother: () -> Unit
)