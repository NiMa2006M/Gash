package com.example.gash.feature.weight

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gash.R
import com.example.gash.core.common.DateParts
import com.example.gash.core.common.dateToMillisAtNoon
import com.example.gash.core.common.formatDate
import com.example.gash.domain.model.WeighingImportResult
import com.example.gash.feature.weight.formatWeightCount
import com.example.gash.ui.theme.GashError_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WeighingImportSheet(
    onDismiss: () -> Unit,
    viewModel: WeighingImportViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val locale = LocalConfiguration.current.locales[0]

    LaunchedEffect(Unit) { viewModel.onOpen(locale) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.onFilePicked(uri.toString())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.weighing_import_title),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = GashTextPrimary
            )

            val result = state.result
            if (result != null) {
                ImportResultCard(result = result, locale = locale)
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GashGreen, contentColor = Color.White)
                ) { Text(stringResource(R.string.weighing_import_close), fontWeight = FontWeight.Bold) }
                return@Column
            }

            Text(
                text = stringResource(R.string.weighing_import_hint),
                fontSize = 13.sp,
                lineHeight = 21.sp,
                color = GashTextSecondary
            )

            OutlinedButton(
                onClick = { picker.launch(arrayOf("*/*")) },
                enabled = !state.isReading && !state.isImporting,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (state.isReading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = GashGreen, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.weighing_import_reading), color = GashGreen)
                } else {
                    Text(
                        text = stringResource(
                            if (state.sheet == null) R.string.weighing_import_choose_file
                            else R.string.weighing_import_change_file
                        ),
                        color = GashGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            state.sheet?.let { sheet ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(GashGreen.copy(alpha = 0.09f))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.weighing_import_found,
                            formatWeightCount(sheet.rows.size, locale)
                        ),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = GashTextPrimary
                    )
                    if (sheet.invalidRows.isNotEmpty()) {
                        Text(
                            text = stringResource(
                                R.string.weighing_import_skipped,
                                formatWeightCount(sheet.invalidRows.size, locale)
                            ),
                            fontSize = 12.sp,
                            color = GashTextSecondary
                        )
                    }
                    if (sheet.mergedDuplicates > 0) {
                        Text(
                            text = stringResource(
                                R.string.weighing_import_merged,
                                formatWeightCount(sheet.mergedDuplicates, locale)
                            ),
                            fontSize = 12.sp,
                            color = GashTextSecondary
                        )
                    }
                }

                SectionTitle(stringResource(R.string.weighing_import_herd_title))
                if (state.herds.isEmpty()) {
                    Text(
                        text = stringResource(R.string.weighing_pick_empty),
                        fontSize = 13.sp,
                        color = GashTextSecondary
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        state.herds.forEach { herd ->
                            FilterChip(
                                selected = herd.id == state.selectedHerdId,
                                onClick = { viewModel.onHerdSelected(herd.id) },
                                label = { Text(herd.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GashGreen.copy(alpha = 0.15f),
                                    selectedLabelColor = GashGreen
                                )
                            )
                        }
                    }
                }

                SectionTitle(stringResource(R.string.weighing_import_date_title))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DateField(
                        value = state.date.year,
                        label = stringResource(R.string.weighing_import_date_year),
                        onChange = { viewModel.onDateChange(ImportDateField.YEAR, it) },
                        modifier = Modifier.weight(1.4f)
                    )
                    DateField(
                        value = state.date.month,
                        label = stringResource(R.string.weighing_import_date_month),
                        onChange = { viewModel.onDateChange(ImportDateField.MONTH, it) },
                        modifier = Modifier.weight(1f)
                    )
                    DateField(
                        value = state.date.day,
                        label = stringResource(R.string.weighing_import_date_day),
                        onChange = { viewModel.onDateChange(ImportDateField.DAY, it) },
                        modifier = Modifier.weight(1f)
                    )
                }
                datePreview(state.date, locale)?.let { preview ->
                    Text(
                        text = stringResource(R.string.weighing_import_date_preview, preview),
                        fontSize = 12.sp,
                        color = GashTextSecondary
                    )
                }
            }

            state.error?.let {
                Text(text = it.asString(), color = GashError_RED, fontSize = 13.sp)
            }

            if (state.sheet != null) {
                Button(
                    onClick = { viewModel.onImportClick(locale) },
                    enabled = state.canImport,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GashGreen, contentColor = Color.White)
                ) {
                    if (state.isImporting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(stringResource(R.string.weighing_import_btn_busy), fontWeight = FontWeight.Bold)
                    } else {
                        Text(
                            text = stringResource(R.string.weighing_import_btn),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GashTextPrimary)
}

@Composable
private fun DateField(
    value: String,
    label: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}

/** تاریخ تایپ‌شده را با قالب خود برنامه (شمسی در فارسی) نشان می‌دهد؛ برای تاریخ نامعتبر null. */
private fun datePreview(fields: ImportDateFields, locale: Locale): String? {
    val year = fields.year.toIntOrNull() ?: return null
    val month = fields.month.toIntOrNull() ?: return null
    val day = fields.day.toIntOrNull() ?: return null
    val millis = dateToMillisAtNoon(DateParts(year, month, day), locale) ?: return null
    return formatDate(millis, locale)
}

@Composable
private fun ImportResultCard(result: WeighingImportResult, locale: Locale) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(GashGreen.copy(alpha = 0.09f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = stringResource(R.string.weighing_import_done_title),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = GashGreen
        )
        Text(
            text = stringResource(R.string.weighing_import_done_session, formatWeightCount(result.sessionId.toInt(), locale)),
            fontSize = 13.sp,
            color = GashTextPrimary
        )
        Text(
            text = stringResource(R.string.weighing_import_done_weighed, formatWeightCount(result.weighedCount, locale)),
            fontSize = 13.sp,
            color = GashTextPrimary
        )
        if (result.newAnimalCount > 0) {
            Text(
                text = stringResource(R.string.weighing_import_done_new, formatWeightCount(result.newAnimalCount, locale)),
                fontSize = 13.sp,
                color = GashTextSecondary
            )
        }
        if (result.ignoredDuplicateCount > 0) {
            Text(
                text = stringResource(
                    R.string.weighing_import_done_duplicates,
                    formatWeightCount(result.ignoredDuplicateCount, locale)
                ),
                fontSize = 13.sp,
                color = GashTextSecondary
            )
        }
        if (result.skippedExpiredCount > 0) {
            Text(
                text = stringResource(
                    R.string.weighing_import_done_expired,
                    formatWeightCount(result.skippedExpiredCount, locale)
                ),
                fontSize = 13.sp,
                color = GashTextSecondary
            )
        }
    }
}
