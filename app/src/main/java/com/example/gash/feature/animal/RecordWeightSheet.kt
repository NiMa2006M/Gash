package com.example.gash.feature.animal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.common.toDecimalOrNull
import com.example.gash.feature.weight.formatWeight
import com.example.gash.feature.weight.rememberWeighingLocale
import com.example.gash.ui.helper.UiText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordWeightSheet(
    lastWeightKg: Double?,
    error: UiText?,
    isSubmitting: Boolean,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var weightText by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val locale = rememberWeighingLocale()

    val weight = weightText.toDecimalOrNull()?.takeIf { it > 0.0 }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.animal_detail_record_weight_title),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it },
                label = { Text(stringResource(R.string.animal_detail_weight_kg_hint)) },
                isError = error != null,
                supportingText = {
                    if (error != null) {
                        Text(error.asString())
                    } else if (lastWeightKg != null) {
                        Text(
                            stringResource(
                                R.string.animal_detail_weight_last_hint,
                                formatWeight(lastWeightKg, locale)
                            )
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { weight?.let(onConfirm) }),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .focusRequester(focusRequester)
            )

            Button(
                onClick = { weight?.let(onConfirm) },
                enabled = !isSubmitting && weight != null,
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Text(text = stringResource(R.string.common_btn_confirm))
            }
        }
    }
}