package com.example.gash.feature.animal

import com.example.gash.domain.model.AnimalTags
import com.example.gash.domain.model.WeightRecord

data class AnimalDetailActions(
    val onBack: () -> Unit,
    val onRecordWeightClick: () -> Unit,
    val onDismissRecordWeight: () -> Unit,
    val onConfirmRecordWeight: (Double) -> Unit,
    val onDeleteWeightClick: (WeightRecord) -> Unit,
    val onDismissDeleteWeight: () -> Unit,
    val onConfirmDeleteWeight: () -> Unit,
    val onEditRfidClick: () -> Unit,
    val onDismissEditRfid: () -> Unit,
    val onConfirmRfid: (String) -> Unit,
    val onRemoveRfidClick: () -> Unit,
    val onDismissRemoveRfid: () -> Unit,
    val onConfirmRemoveRfid: () -> Unit,
    val onClearError: () -> Unit,
    val onEditTagsClick: () -> Unit,
    val onDismissEditTags: () -> Unit,
    val onConfirmEditTags: (AnimalTags) -> Unit,
    val onMoveHerdClick: () -> Unit,
    val onDismissMoveHerd: () -> Unit,
    val onHerdSelected: (Long) -> Unit,
    val onExpireClick: () -> Unit,
    val onDismissExpireConfirm: () -> Unit,
    val onConfirmExpire: () -> Unit,
    val onRestoreClick: () -> Unit
)
