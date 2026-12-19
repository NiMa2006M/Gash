package com.example.gash.feature.treatment

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.gash.R
import com.example.gash.feature.weight.formatWeightCount
import com.example.gash.feature.weight.rememberWeighingLocale
import com.example.gash.ui.theme.GashDanger_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreatmentFormSheetsAndDialogs(
    uiState: TreatmentFormUiState,
    actions: TreatmentFormActions
) {
    val locale = rememberWeighingLocale()

    when (uiState.picker) {
        TreatmentPicker.HERD -> ModalBottomSheet(onDismissRequest = actions.onDismissPicker) {
            LazyColumn(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                item {
                    Text(
                        text = stringResource(R.string.treatment_picker_group_title),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
                if (!uiState.isGroup) {
                    item {
                        ListItem(
                            headlineContent = { Text(stringResource(R.string.treatment_group_none)) },
                            modifier = Modifier.clickable { actions.onHerdSelected(null, null) }
                        )
                    }
                }
                items(uiState.herds, key = { it.id }) { herd ->
                    ListItem(
                        headlineContent = {
                            Text(
                                text = herd.name,
                                fontWeight = if (herd.id == uiState.herdId) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        supportingContent = {
                            Text(
                                text = stringResource(
                                    R.string.treatment_group_animals,
                                    formatWeightCount(herd.animalCount, locale)
                                ),
                                color = GashTextSecondary
                            )
                        },
                        modifier = Modifier.clickable { actions.onHerdSelected(herd.id, herd.name) }
                    )
                }
            }
        }

        TreatmentPicker.DISEASE -> ModalBottomSheet(
            onDismissRequest = actions.onDismissPicker,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.treatment_picker_disease_title),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                OutlinedTextField(
                    value = uiState.diseaseQuery,
                    onValueChange = actions.onDiseaseQueryChange,
                    label = { Text(stringResource(R.string.treatment_disease_search_hint)) },
                    isError = uiState.diseaseError != null,
                    supportingText = { uiState.diseaseError?.let { Text(it.asString()) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { if (uiState.canAddDiseaseQuery) actions.onAddDisease() }),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                )

                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).padding(bottom = 24.dp)) {
                    if (uiState.canAddDiseaseQuery) {
                        item {
                            ListItem(
                                leadingContent = {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = GashGreen)
                                },
                                headlineContent = {
                                    Text(
                                        text = stringResource(
                                            R.string.treatment_disease_add,
                                            uiState.diseaseQuery.trim()
                                        ),
                                        color = GashGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                modifier = Modifier.clickable(onClick = actions.onAddDisease)
                            )
                        }
                    }

                    val visible = uiState.visibleDiseases
                    if (visible.isEmpty() && !uiState.canAddDiseaseQuery) {
                        item {
                            Text(
                                text = stringResource(R.string.treatment_disease_empty),
                                color = GashTextSecondary,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                    items(visible, key = { it.id }) { disease ->
                        val selected = disease.id == uiState.disease?.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { actions.onDiseaseSelected(disease.id) }
                                .padding(start = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = disease.name,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) GashGreen else Color.Unspecified,
                                modifier = Modifier.weight(1f).padding(vertical = 14.dp)
                            )

                            IconButton(onClick = { actions.onArchiveDiseaseClick(disease) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.common_btn_delete),
                                    tint = GashTextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        TreatmentPicker.TREATMENT -> ModalBottomSheet(
            onDismissRequest = actions.onDismissPicker,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.treatment_picker_treatment_title),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                OutlinedTextField(
                    value = uiState.treatmentQuery,
                    onValueChange = actions.onTreatmentQueryChange,
                    label = { Text(stringResource(R.string.treatment_picker_search_hint)) },
                    isError = uiState.treatmentError != null,
                    supportingText = { uiState.treatmentError?.let { Text(it.asString()) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { if (uiState.canAddTreatmentQuery) actions.onAddTreatment() }),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                )

                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).padding(bottom = 24.dp)) {
                    if (uiState.canAddTreatmentQuery) {
                        item {
                            ListItem(
                                leadingContent = {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = GashGreen)
                                },
                                headlineContent = {
                                    Text(
                                        text = stringResource(
                                            R.string.treatment_picker_add,
                                            uiState.treatmentQuery.trim()
                                        ),
                                        color = GashGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                modifier = Modifier.clickable(onClick = actions.onAddTreatment)
                            )
                        }
                    }

                    val visible = uiState.visibleTreatments
                    if (visible.isEmpty() && !uiState.canAddTreatmentQuery) {
                        item {
                            Text(
                                text = stringResource(R.string.treatment_picker_empty),
                                color = GashTextSecondary,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                    items(visible, key = { it.id }) { treatment ->
                        val selected = treatment.id == uiState.treatment?.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { actions.onTreatmentSelected(treatment.id) }
                                .padding(start = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = treatment.name,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) GashGreen else Color.Unspecified,
                                modifier = Modifier.weight(1f).padding(vertical = 14.dp)
                            )
                            IconButton(onClick = { actions.onArchiveTreatmentClick(treatment) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.common_btn_delete),
                                    tint = GashTextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        null -> Unit
    }

    uiState.diseasePendingArchive?.let { disease ->
        AlertDialog(
            onDismissRequest = actions.onDismissArchiveDisease,
            title = { Text(stringResource(R.string.treatment_remove_disease_title)) },
            text = { Text(stringResource(R.string.treatment_remove_disease_message, disease.name)) },
            confirmButton = {
                TextButton(onClick = actions.onConfirmArchiveDisease) {
                    Text(stringResource(R.string.common_btn_delete), color = GashDanger_RED)
                }
            },
            dismissButton = {
                TextButton(onClick = actions.onDismissArchiveDisease) {
                    Text(stringResource(R.string.common_btn_cancel))
                }
            }
        )
    }

    uiState.treatmentPendingArchive?.let { treatment ->
        AlertDialog(
            onDismissRequest = actions.onDismissArchiveTreatment,
            title = { Text(stringResource(R.string.treatment_remove_title)) },
            text = { Text(stringResource(R.string.treatment_remove_message, treatment.name)) },
            confirmButton = {
                TextButton(onClick = actions.onConfirmArchiveTreatment) {
                    Text(stringResource(R.string.common_btn_delete), color = GashDanger_RED)
                }
            },
            dismissButton = {
                TextButton(onClick = actions.onDismissArchiveTreatment) {
                    Text(stringResource(R.string.common_btn_cancel))
                }
            }
        )
    }

    uiState.savedAnimalCount?.let { count ->
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.treatment_saved_title)) },
            text = {
                Text(stringResource(R.string.treatment_saved_message, formatWeightCount(count, locale)))
            },
            confirmButton = {
                TextButton(onClick = actions.onBack) { Text(stringResource(R.string.treatment_saved_done)) }
            },
            dismissButton = {
                TextButton(onClick = actions.onRecordAnother) {
                    Text(stringResource(R.string.treatment_saved_another))
                }
            }
        )
    }
}