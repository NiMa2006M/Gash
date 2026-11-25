package com.example.gash.feature.herd

import android.R.attr.fontWeight
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.common.toAsciiDigits
import com.example.gash.core.feedback.FeedbackType
import com.example.gash.core.feedback.LocalFeedback
import com.example.gash.domain.model.AnimalTags
import com.example.gash.domain.model.TagConfig
import com.example.gash.feature.animal.AnimalTagFields
import com.example.gash.ui.theme.GashError_RED
import com.example.gash.ui.theme.GashGreen


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterNewAnimalSheet(
    tagConfigs: List<TagConfig>,
    registeredCount: Int,
    feedback: RegisterNewFeedback?,
    isSubmitting: Boolean,
    onConfirm: (rfidCode: String?, tags: AnimalTags) -> Unit,
    onClearFeedback: () -> Unit,
    onDismiss: () -> Unit
) {
    var rfidCode by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf(AnimalTags.EMPTY) }
    var keepTags by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }
    val player = LocalFeedback.current

    val hasTags = tagConfigs.isNotEmpty()
    val canSubmit = rfidCode.isNotBlank() || tags.normalized() != AnimalTags.EMPTY

    fun submit(code: String) {
        onConfirm(code.trim().ifEmpty { null }, tags)
        rfidCode = ""
    }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    LaunchedEffect(feedback?.id) {
        if (feedback == null) return@LaunchedEffect
        if (feedback is RegisterNewFeedback.Success) {
            if (!keepTags) tags = AnimalTags.EMPTY
            player?.play(FeedbackType.Success)
        } else {
            player?.play(FeedbackType.Error)
        }
        focusRequester.requestFocus()
    }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.herd_detail_register_new_title),
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold
                )
                if (registeredCount > 0) {
                    Text(
                        text = stringResource(R.string.herd_detail_register_counter, registeredCount),
                        color = GashGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedTextField(
                value = rfidCode,
                onValueChange = { input ->
                    val raw = input.toAsciiDigits()
                    if (feedback != null) {
                        onClearFeedback()
                    }

                    if (raw.any { it == '\n' || it == '\r' }) {
                        val cleaned = raw.filterNot { it == '\n' || it == '\r' }
                        if (cleaned.isNotBlank()) submit(cleaned) else rfidCode = ""
                    } else {
                        rfidCode = raw
                    }
                },
                placeholder = { Text(stringResource(R.string.herd_detail_rfid_optional_hint)) },
                supportingText = { Text(stringResource(R.string.herd_detail_rfid_scan_hint)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = if (hasTags) ImeAction.Next else ImeAction.Done,
                    keyboardType = KeyboardType.Number
                ),
                keyboardActions = KeyboardActions(
                    onDone = { if (canSubmit) submit(rfidCode) }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .focusRequester(focusRequester)
                    .onPreviewKeyEvent { event ->
                        if (event.key == Key.Enter || event.key == Key.NumPadEnter) {
                            if (event.type == KeyEventType.KeyDown && rfidCode.isNotBlank()) {
                                submit(rfidCode)
                            }
                            true
                        } else {
                            false
                        }
                    }
            )

            when (feedback) {
                is RegisterNewFeedback.Success -> Text(
                    text = stringResource(
                        R.string.herd_detail_register_success,
                        feedback.rfidCode ?: stringResource(R.string.animal_list_item_no_rfid)
                    ),
                    color = GashGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                is RegisterNewFeedback.Failure -> Text(
                    text = stringResource(
                        R.string.herd_detail_register_failure,
                        feedback.rfidCode ?: stringResource(R.string.animal_list_item_no_rfid),
                        feedback.message.asString()
                    ),
                    color = GashError_RED,
                    fontSize = 13.sp
                )
                null -> Unit
            }

            if (hasTags) {
                Spacer(Modifier.height(12.dp))
                AnimalTagFields(
                    tagConfigs = tagConfigs,
                    values = tags,
                    onValueChange = { slot, value ->
                        if (feedback != null) {
                            onClearFeedback()
                        }
                        tags = tags.withValue(slot, value)
                    },
                    onDone = { if (canSubmit) submit(rfidCode) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = keepTags, onCheckedChange = { keepTags = it })
                    Text(text = stringResource(R.string.herd_detail_keep_tags), fontSize = 13.sp)
                }
            }

            Button(
                onClick = { submit(rfidCode) },
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text(text = stringResource(R.string.herd_detail_register_and_next))
            }

            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Text(text = stringResource(R.string.herd_detail_register_finish))
            }
        }
    }
}