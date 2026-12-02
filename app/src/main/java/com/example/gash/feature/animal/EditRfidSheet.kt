package com.example.gash.feature.animal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.common.toAsciiDigits
import com.example.gash.core.common.withAsciiDigits
import com.example.gash.ui.helper.UiText
import com.example.gash.ui.theme.GashDanger_RED
import com.example.gash.ui.theme.GashTextSecondary


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRfidSheet(
    currentCode: String?,
    error: UiText?,
    isSubmitting: Boolean,
    onConfirm: (String) -> Unit,
    onRemove: () -> Unit,
    onClearError: () -> Unit,
    onDismiss: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val hasCurrent = !currentCode.isNullOrBlank()

    val normalized = code.trim().withAsciiDigits()
    val sameAsCurrent = hasCurrent && normalized == currentCode
    val canSave = !isSubmitting && normalized.isNotEmpty() && !sameAsCurrent

    fun submit(value: String) {
        val cleaned = value.trim().withAsciiDigits()
        if (cleaned.isNotEmpty() && cleaned != currentCode && !isSubmitting) onConfirm(cleaned)
    }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = stringResource(
                    if (hasCurrent) R.string.animal_detail_rfid_edit_title
                    else R.string.animal_detail_rfid_assign_title
                ),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            if (hasCurrent) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.animal_detail_rfid_replace_note),
                    color = GashTextSecondary,
                    fontSize = 13.sp
                )
            }

            OutlinedTextField(
                value = code,
                onValueChange = { input ->
                    if (error != null) onClearError()
                    val raw = input.toAsciiDigits()
                    if (raw.any { it == '\n' || it == '\r' }) {
                        val cleaned = raw.filterNot { it == '\n' || it == '\r' }
                        if (cleaned.isNotBlank()) submit(cleaned) else code = ""
                    } else {
                        code = raw
                    }
                },
                label = { Text(stringResource(R.string.animal_detail_rfid_edit_hint)) },
                isError = error != null || sameAsCurrent,
                supportingText = {
                    Text(
                        when {
                            error != null -> error.asString()
                            sameAsCurrent -> stringResource(R.string.animal_detail_rfid_same_code)
                            else -> stringResource(R.string.animal_detail_rfid_edit_scan_hint)
                        }
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { submit(code) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
                    .focusRequester(focusRequester)
                    .onPreviewKeyEvent { event ->
                        if (event.key == Key.Enter || event.key == Key.NumPadEnter) {
                            if (event.type == KeyEventType.KeyDown) submit(code)
                            true
                        } else {
                            false
                        }
                    }
            )

            Button(
                onClick = { submit(code) },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text(text = stringResource(R.string.common_btn_save))
            }

            if (hasCurrent) {
                TextButton(
                    onClick = onRemove,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.animal_detail_rfid_remove_button),
                        color = GashDanger_RED
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
