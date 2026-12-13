package com.example.gash.feature.treatment

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.gash.R
import com.example.gash.feature.weight.formatWeightCount
import com.example.gash.feature.weight.rememberWeighingLocale
import com.example.gash.ui.theme.GashDanger_RED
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = stringResource(R.string.treatment_picker_group_title),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                // A group treatment needs a real herd; an individual one may have no group.
                if (!uiState.isGroup) {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.treatment_group_none)) },
                        modifier = Modifier.clickable { actions.onHerdSelected(null, null) }
                    )
                }
                uiState.herds.forEach { herd ->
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

        TreatmentPicker.DISEASE -> ModalBottomSheet(onDismissRequest = actions.onDismissPicker) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = stringResource(R.string.treatment_picker_disease_title),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )

                // Add a disease that is not in the list yet; it is selected right away.
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    OutlinedTextField(
                        value = uiState.newDiseaseText,
                        onValueChange = actions.onNewDiseaseChange,
                        label = { Text(stringResource(R.string.treatment_disease_new_hint)) },
                        isError = uiState.diseaseError != null,
                        supportingText = { uiState.diseaseError?.let { Text(it.asString()) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { actions.onAddDisease() }),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = actions.onAddDisease,
                        enabled = uiState.newDiseaseText.isNotBlank(),
                        modifier = Modifier.padding(start = 8.dp, top = 8.dp)
                    ) {
                        Text(stringResource(R.string.common_btn_add))
                    }
                }

                uiState.diseases.forEach { disease ->
                    ListItem(
                        headlineContent = {
                            Text(
                                text = disease.name,
                                fontWeight = if (disease.id == uiState.disease?.id) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        modifier = Modifier.clickable { actions.onDiseaseSelected(disease.id) }
                    )
                }
            }
        }

        null -> Unit
    }

    uiState.protocolPendingArchive?.let { protocol ->
        AlertDialog(
            onDismissRequest = actions.onDismissArchiveProtocol,
            title = { Text(stringResource(R.string.treatment_remove_protocol_title)) },
            text = { Text(stringResource(R.string.treatment_remove_protocol_message, protocol.name)) },
            confirmButton = {
                TextButton(onClick = actions.onConfirmArchiveProtocol) {
                    Text(stringResource(R.string.common_btn_delete), color = GashDanger_RED)
                }
            },
            dismissButton = {
                TextButton(onClick = actions.onDismissArchiveProtocol) {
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
