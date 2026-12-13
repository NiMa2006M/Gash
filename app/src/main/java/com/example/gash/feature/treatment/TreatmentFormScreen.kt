package com.example.gash.feature.treatment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.operation.OperationHeader
import com.example.gash.feature.weight.formatWeightCount
import com.example.gash.feature.weight.rememberWeighingLocale
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashDanger_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashSurface
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

@Composable
fun TreatmentFormScreen(
    uiState: TreatmentFormUiState,
    actions: TreatmentFormActions
) {
    val locale = rememberWeighingLocale()
    val animal = uiState.animal

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GashBackground_GRAY)
            .imePadding()
    ) {
        OperationHeader(
            title = stringResource(
                if (uiState.isGroup) R.string.treatment_form_title_group
                else R.string.treatment_form_title_individual
            ),
            subtitle = stringResource(R.string.treatment_form_subtitle),
            iconRes = R.drawable.gash_home_icon_disease,
            onBack = actions.onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            var step = 1

            // ---- individual: plate number ----
            if (!uiState.isGroup) {
                StepCard(
                    number = step++,
                    title = stringResource(R.string.treatment_step_plaque),
                    done = animal != null
                ) {
                    PlaqueField(uiState, actions)
                    if (animal != null) {
                        Spacer(Modifier.height(10.dp))
                        FoundAnimalCard(
                            title = stringResource(R.string.animal_list_item_title, animal.id),
                            rfid = animal.activeRfidCode
                        )
                    }
                }
            }

            // ---- group name ----
            if (uiState.isGroup || animal != null) {
                StepCard(
                    number = step++,
                    title = stringResource(R.string.treatment_step_group),
                    done = uiState.isGroup && uiState.herdId != null || !uiState.isGroup && animal != null
                ) {
                    SelectorField(
                        value = uiState.herdName
                            ?: if (uiState.isGroup) null else stringResource(R.string.treatment_group_none),
                        placeholder = stringResource(R.string.treatment_group_placeholder),
                        onClick = { actions.onOpenPicker(TreatmentPicker.HERD) }
                    )
                    if (uiState.isGroup && uiState.herdId != null) {
                        Spacer(Modifier.height(8.dp))
                        val count = uiState.herdAnimalCount ?: 0
                        Text(
                            text = if (count > 0) stringResource(
                                R.string.treatment_group_animals,
                                formatWeightCount(count, locale)
                            ) else stringResource(R.string.error_herd_has_no_animals),
                            fontSize = 12.sp,
                            color = if (count > 0) GashTextSecondary else GashDanger_RED
                        )
                    }
                }
            }

            // ---- disease ----
            if (uiState.isTargetReady) {
                StepCard(
                    number = step++,
                    title = stringResource(R.string.treatment_step_disease),
                    done = uiState.disease != null
                ) {
                    SelectorField(
                        value = uiState.disease?.name,
                        placeholder = stringResource(R.string.treatment_disease_placeholder),
                        onClick = { actions.onOpenPicker(TreatmentPicker.DISEASE) }
                    )
                }
            }

            // ---- treatment ----
            if (uiState.isDiseaseReady) {
                StepCard(
                    number = step++,
                    title = stringResource(R.string.treatment_step_treatment),
                    done = uiState.treatmentName.isNotBlank()
                ) {
                    TreatmentFields(uiState, actions)
                }
            }
        }

        // ---- bottom bar ----
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(GashSurface)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            uiState.error?.let {
                Text(
                    text = it.asString(),
                    color = GashDanger_RED,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            Button(
                onClick = actions.onSave,
                enabled = uiState.canSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text(stringResource(R.string.treatment_btn_save))
                }
            }
        }
    }

    TreatmentFormSheetsAndDialogs(uiState, actions)
}

@Composable
private fun StepCard(
    number: Int,
    title: String,
    done: Boolean,
    content: @Composable () -> Unit
) {
    val locale = rememberWeighingLocale()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(GashSurface)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(if (done) GashGreen else GashBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (done) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                } else {
                    Text(
                        text = formatWeightCount(number, locale),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = GashTextSecondary
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GashTextPrimary)
        }
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun PlaqueField(uiState: TreatmentFormUiState, actions: TreatmentFormActions) {
    OutlinedTextField(
        value = uiState.plaqueText,
        onValueChange = actions.onPlaqueChange,
        label = { Text(stringResource(R.string.treatment_plaque_hint)) },
        isError = uiState.plaqueError != null,
        supportingText = { uiState.plaqueError?.let { Text(it.asString()) } },
        singleLine = true,
        trailingIcon = {
            if (uiState.isLookingUp) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                IconButton(onClick = actions.onFindAnimal, enabled = uiState.plaqueText.isNotBlank()) {
                    Icon(Icons.Default.Search, contentDescription = stringResource(R.string.treatment_plaque_find))
                }
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { actions.onFindAnimal() }),
        modifier = Modifier
            .fillMaxWidth()
            // A keyboard-wedge RFID reader "types" the code and presses Enter.
            .onPreviewKeyEvent { event ->
                if (event.key == Key.Enter || event.key == Key.NumPadEnter) {
                    if (event.type == KeyEventType.KeyDown) actions.onFindAnimal()
                    true
                } else {
                    false
                }
            }
    )
}

@Composable
private fun FoundAnimalCard(title: String, rfid: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(GashGreen.copy(alpha = 0.09f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.icon_herd_management),
            contentDescription = null,
            tint = GashGreen,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(text = title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = GashTextPrimary)
            if (!rfid.isNullOrBlank()) {
                Text(text = rfid, fontSize = 12.sp, color = GashTextSecondary)
            }
        }
    }
}

@Composable
private fun SelectorField(
    value: String?,
    placeholder: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(BorderStroke(1.dp, GashBorder), RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = value ?: placeholder,
            color = if (value == null) GashTextSecondary else GashTextPrimary,
            fontWeight = if (value == null) FontWeight.Normal else FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = GashTextSecondary)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TreatmentFields(uiState: TreatmentFormUiState, actions: TreatmentFormActions) {
    Column {
        // Saved protocols for this disease; "New" starts from an empty form.
        if (uiState.protocols.isNotEmpty()) {
            Text(
                text = stringResource(R.string.treatment_protocols_title),
                fontSize = 12.sp,
                color = GashTextSecondary
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedProtocolId == null,
                    onClick = { actions.onProtocolSelected(null) },
                    label = { Text(stringResource(R.string.treatment_protocol_new)) }
                )
                uiState.protocols.forEach { protocol ->
                    FilterChip(
                        selected = protocol.id == uiState.selectedProtocolId,
                        onClick = { actions.onProtocolSelected(protocol) },
                        label = { Text(protocol.name) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        OutlinedTextField(
            value = uiState.treatmentName,
            onValueChange = actions.onTreatmentNameChange,
            label = { Text(stringResource(R.string.treatment_field_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = uiState.dosageText,
                onValueChange = actions.onDosageChange,
                label = { Text(stringResource(R.string.treatment_field_dosage)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = uiState.durationText,
                onValueChange = actions.onDurationChange,
                label = { Text(stringResource(R.string.treatment_field_duration)) },
                isError = !uiState.isDurationValid,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = uiState.notes,
            onValueChange = actions.onNotesChange,
            label = { Text(stringResource(R.string.treatment_field_notes)) },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth()
        )

        if (uiState.selectedProtocolId == null && uiState.treatmentName.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Checkbox) { actions.onSaveAsProtocolChange(!uiState.saveAsProtocol) }
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = uiState.saveAsProtocol, onCheckedChange = actions.onSaveAsProtocolChange)
                Text(text = stringResource(R.string.treatment_save_as_protocol), fontSize = 13.sp)
            }
        }

        if (uiState.selectedProtocolId != null) {
            TextButton(onClick = actions.onArchiveProtocolClick) {
                Text(
                    text = stringResource(R.string.treatment_remove_protocol),
                    color = GashDanger_RED,
                    fontSize = 13.sp
                )
            }
        }
    }
}
