package com.example.gash.feature.animal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.common.formatDate
import com.example.gash.feature.weight.formatWeight
import com.example.gash.feature.weight.formatWeightCount
import com.example.gash.feature.weight.rememberWeighingLocale
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashError_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashSurface

@Composable
fun AnimalDetailScreen(
    uiState: AnimalDetailUiState,
    actions: AnimalDetailActions
) {
    val animal = uiState.animal
    val isExpired = animal?.expiredAt != null
    val locale = rememberWeighingLocale()
    val summary = uiState.weightSummary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GashBackground_GRAY)
    ) {
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GashGreen, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                IconButton(onClick = actions.onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.common_btn_back),
                        tint = Color.White
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimalAvatar()
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.animal_list_item_title, animal?.id ?: 0),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusChip(
                                text = stringResource(
                                    if (isExpired) R.string.animal_detail_status_expired
                                    else R.string.animal_detail_status_active
                                ),
                                background = if (isExpired) GashError_RED.copy(alpha = 0.35f)
                                else Color.White.copy(alpha = 0.25f)
                            )
                            animal?.let {
                                StatusChip(
                                    text = stringResource(
                                        R.string.animal_detail_registered_on,
                                        formatDate(it.createdAt, locale)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .background(GashSurface, RoundedCornerShape(18.dp))
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatTile(
                    value = summary.latest?.let { formatWeight(it.weightKg, locale) } ?: "-",
                    label = stringResource(R.string.animal_detail_latest_weight),
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = uiState.herd?.name ?: stringResource(R.string.animal_detail_no_herd),
                    label = stringResource(R.string.animal_detail_herd_label),
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = formatWeightCount(uiState.vaccinations.size, locale),
                    label = stringResource(R.string.animal_detail_vaccines_stat),
                    modifier = Modifier.weight(1f)
                )
            }

            // ---- sections ----
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (animal != null) {
                    AnimalRfidCard(
                        activeRfidCode = animal.activeRfidCode,
                        history = uiState.rfidHistory,
                        canEdit = !isExpired,
                        onEditClick = actions.onEditRfidClick
                    )
                }

                if (uiState.enabledTags.isNotEmpty() && animal != null) {
                    AnimalTagsCard(
                        tagConfigs = uiState.enabledTags,
                        tags = animal.tags,
                        canEdit = !isExpired,
                        onEditClick = actions.onEditTagsClick
                    )
                }

                AnimalWeightSection(
                    summary = summary,
                    history = uiState.weightHistory,
                    entries = uiState.weightEntries,
                    canRecord = !isExpired,
                    onRecordClick = actions.onRecordWeightClick,
                    onDeleteClick = actions.onDeleteWeightClick
                )

                AnimalVaccinationCard(vaccinations = uiState.vaccinations)

                AnimalTreatmentCard(treatments = uiState.treatments)

            }
            Spacer(Modifier.height(12.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GashSurface)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(onClick = actions.onMoveHerdClick, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.animal_detail_move_herd_button))
            }
            if (isExpired) {
                Button(
                    onClick = actions.onRestoreClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = GashGreen)
                ) { Text(stringResource(R.string.animal_detail_restore_button)) }
            } else {
                Button(
                    onClick = actions.onExpireClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = GashError_RED)
                ) { Text(stringResource(R.string.animal_detail_expire_button)) }
            }
        }
    }

    if (uiState.isMoveHerdSheetOpen) {
        MoveHerdSheet(
            herds = uiState.availableHerds,
            currentHerdId = animal?.herdId,
            onHerdSelected = actions.onHerdSelected,
            onDismiss = actions.onDismissMoveHerd
        )
    }

    if (uiState.isRecordWeightSheetOpen) {
        RecordWeightSheet(
            lastWeightKg = summary.latest?.weightKg,
            error = uiState.error,
            isSubmitting = uiState.isSubmitting,
            onConfirm = actions.onConfirmRecordWeight,
            onDismiss = actions.onDismissRecordWeight
        )
    }

    uiState.weightPendingDelete?.let { record ->
        DeleteWeightConfirmDialog(
            record = record,
            onConfirm = actions.onConfirmDeleteWeight,
            onDismiss = actions.onDismissDeleteWeight
        )
    }

    if (uiState.isExpireConfirmOpen) {
        ExpireConfirmDialog(onConfirm = actions.onConfirmExpire, onDismiss = actions.onDismissExpireConfirm)
    }

    if (uiState.isEditRfidSheetOpen && animal != null) {
        EditRfidSheet(
            currentCode = animal.activeRfidCode,
            error = uiState.error,
            isSubmitting = uiState.isSubmitting,
            onConfirm = actions.onConfirmRfid,
            onRemove = actions.onRemoveRfidClick,
            onClearError = actions.onClearError,
            onDismiss = actions.onDismissEditRfid
        )
    }

    if (uiState.isRemoveRfidConfirmOpen && animal?.activeRfidCode != null) {
        RemoveRfidConfirmDialog(
            code = animal.activeRfidCode.orEmpty(),
            onConfirm = actions.onConfirmRemoveRfid,
            onDismiss = actions.onDismissRemoveRfid
        )
    }

    if (uiState.isEditTagsSheetOpen && animal != null) {
        EditTagsSheet(
            tagConfigs = uiState.enabledTags,
            initialTags = animal.tags,
            error = uiState.error,
            isSubmitting = uiState.isSubmitting,
            onConfirm = actions.onConfirmEditTags,
            onDismiss = actions.onDismissEditTags
        )
    }
}

@Composable
private fun AnimalAvatar() {
    Box(
        modifier = Modifier.size(56.dp).background(Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.icon_herd_management),
            contentDescription = null,
            tint = GashGreen,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
private fun StatusChip(text: String, background: Color = Color.White.copy(alpha = 0.2f)) {
    Box(
        modifier = Modifier
            .background(background, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text = text, color = Color.White, fontSize = 11.sp)
    }
}
