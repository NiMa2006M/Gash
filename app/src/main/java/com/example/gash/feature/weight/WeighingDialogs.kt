package com.example.gash.feature.weight

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.domain.model.Animal
import com.example.gash.domain.model.DuplicatePolicy
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashDanger_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeighingManualEntrySheet(
    entry: ManualEntryState,
    sessionHerdId: Long?,
    onQueryChange: (String) -> Unit,
    onSelect: (Long) -> Unit,
    onRegisterNew: () -> Unit,
    onDismiss: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.weighing_manual_title),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = GashTextPrimary
            )
            Text(
                text = stringResource(R.string.weighing_manual_hint),
                fontSize = 13.sp,
                color = GashTextSecondary
            )

            OutlinedTextField(
                value = entry.query,
                onValueChange = onQueryChange,
                singleLine = true,
                label = { Text(stringResource(R.string.weighing_manual_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
            )

            when {
                entry.results.isNotEmpty() -> LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                    items(entry.results, key = { it.id }) { animal ->
                        ManualResultRow(animal = animal, sessionHerdId = sessionHerdId, onClick = { onSelect(animal.id) })
                        HorizontalDivider(color = GashBorder)
                    }
                }

                entry.searched && entry.query.isNotBlank() -> Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.weighing_manual_not_found),
                        fontSize = 13.sp,
                        color = GashTextSecondary
                    )
                    Button(
                        onClick = onRegisterNew,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GashGreen, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.weighing_manual_register_new, entry.query.trim()))
                    }
                }
            }
        }
    }
}

@Composable
private fun ManualResultRow(animal: Animal, sessionHerdId: Long?, onClick: () -> Unit) {
    val inHerd = animal.herdId != null && animal.herdId == sessionHerdId
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = animalLabel(animal.tags, animal.activeRfidCode),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = GashTextPrimary
            )
            animal.activeRfidCode?.takeIf { it.isNotBlank() }?.let {
                Text(text = it, fontSize = 11.sp, color = GashTextSecondary)
            }
        }
        val chipColor = if (inHerd) GashGreen else GashOrange
        Text(
            text = stringResource(if (inHerd) R.string.weighing_chip_in_herd else R.string.weighing_chip_other_herd),
            fontSize = 11.sp,
            color = chipColor,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(chipColor.copy(alpha = 0.12f))
                .padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun WeighingUnknownTagDialog(
    prompt: UnknownTagPrompt,
    herdName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val locale = rememberWeighingLocale()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.weighing_unknown_title)) },
        text = {
            Text(
                stringResource(
                    R.string.weighing_unknown_message,
                    prompt.code,
                    herdName,
                    formatWeight(prompt.weightKg, locale, decimals = 2)
                )
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.weighing_unknown_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.weighing_dialog_cancel)) }
        }
    )
}

@Composable
fun WeighingDuplicateDialog(
    prompt: DuplicatePrompt,
    onChoice: (DuplicatePolicy?) -> Unit
) {
    val locale = rememberWeighingLocale()
    AlertDialog(
        onDismissRequest = { onChoice(null) },
        title = { Text(stringResource(R.string.weighing_duplicate_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = animalLabel(prompt.tags, null),
                    fontWeight = FontWeight.Bold,
                    color = GashTextPrimary
                )
                Text(
                    stringResource(
                        R.string.weighing_duplicate_message,
                        formatWeight(prompt.existingWeightKg, locale, decimals = 2),
                        formatWeight(prompt.newWeightKg, locale, decimals = 2)
                    )
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { onChoice(DuplicatePolicy.REPLACE) }) {
                    Text(stringResource(R.string.weighing_duplicate_replace))
                }
                TextButton(onClick = { onChoice(DuplicatePolicy.ADD_NEW) }) {
                    Text(stringResource(R.string.weighing_duplicate_add))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = { onChoice(null) }) {
                Text(stringResource(R.string.weighing_dialog_cancel), color = GashDanger_RED)
            }
        }
    )
}

@Composable
fun WeighingFinishDialog(
    state: WeighingUiState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val locale = rememberWeighingLocale()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.weighing_finish_title)) },
        text = {
            Text(
                if (state.sessionCount == 0) {
                    stringResource(R.string.weighing_finish_empty)
                } else {
                    stringResource(
                        R.string.weighing_finish_message,
                        formatWeightCount(state.sessionCount, locale),
                        formatWeight(state.sessionTotalKg, locale),
                        formatWeight(state.sessionAverageKg, locale)
                    )
                }
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.weighing_finish_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.weighing_dialog_cancel)) }
        }
    )
}
