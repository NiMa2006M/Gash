package com.example.gash.feature.animal

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.gash.R
import com.example.gash.core.common.formatDate
import com.example.gash.domain.model.WeightRecord
import com.example.gash.feature.weight.formatWeight
import com.example.gash.feature.weight.rememberWeighingLocale
import com.example.gash.ui.theme.GashDanger_RED

@Composable
fun RemoveRfidConfirmDialog(
    code: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.animal_detail_rfid_remove_confirm_title)) },
        text = { Text(stringResource(R.string.animal_detail_rfid_remove_confirm_message, code)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.common_btn_confirm), color = GashDanger_RED)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_btn_cancel)) }
        }
    )
}

@Composable
fun DeleteWeightConfirmDialog(
    record: WeightRecord,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val locale = rememberWeighingLocale()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.animal_detail_weight_delete_title)) },
        text = {
            Text(
                stringResource(
                    R.string.animal_detail_weight_delete_message,
                    formatWeight(record.weightKg, locale),
                    formatDate(record.recordedAt, locale)
                )
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.common_btn_delete), color = GashDanger_RED)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_btn_cancel)) }
        }
    )
}
