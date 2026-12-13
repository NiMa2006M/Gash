package com.example.gash.feature.treatment

import com.example.gash.domain.model.TreatmentProtocol

class TreatmentFormActions(
    val onBack: () -> Unit,
    val onPlaqueChange: (String) -> Unit,
    val onFindAnimal: () -> Unit,
    val onOpenPicker: (TreatmentPicker) -> Unit,
    val onDismissPicker: () -> Unit,
    val onHerdSelected: (Long?, String?) -> Unit,
    val onDiseaseSelected: (Long) -> Unit,
    val onNewDiseaseChange: (String) -> Unit,
    val onAddDisease: () -> Unit,
    val onProtocolSelected: (TreatmentProtocol?) -> Unit,
    val onTreatmentNameChange: (String) -> Unit,
    val onDosageChange: (String) -> Unit,
    val onDurationChange: (String) -> Unit,
    val onNotesChange: (String) -> Unit,
    val onSaveAsProtocolChange: (Boolean) -> Unit,
    val onArchiveProtocolClick: () -> Unit,
    val onDismissArchiveProtocol: () -> Unit,
    val onConfirmArchiveProtocol: () -> Unit,
    val onSave: () -> Unit,
    val onRecordAnother: () -> Unit
)
