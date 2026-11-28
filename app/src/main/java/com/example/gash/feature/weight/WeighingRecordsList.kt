package com.example.gash.feature.weight

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.common.formatTime
import com.example.gash.domain.model.WeighingRecord
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashBackground_WHITE
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

@Composable
fun WeighingRecentRecords(
    state: WeighingUiState,
    onShowAll: () -> Unit,
    onRemeasure: () -> Unit,
    onCancelRemeasure: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = rememberWeighingLocale()
    val recent = state.recentRecords

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.weighing_recent_title),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = GashTextPrimary,
                modifier = Modifier.weight(1f)
            )
            if (state.sessionCount > recent.size) {
                TextButton(onClick = onShowAll) {
                    Text(
                        text = stringResource(R.string.weighing_recent_all, formatWeightCount(state.sessionCount, locale)),
                        color = GashGreen,
                        fontSize = 13.sp
                    )
                }
            }
        }

        if (state.isRemeasuring) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GashOrange.copy(alpha = 0.14f))
                    .padding(start = 14.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.weighing_remeasure_banner),
                    fontSize = 13.sp,
                    color = GashTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onCancelRemeasure) {
                    Text(stringResource(R.string.weighing_remeasure_cancel), color = GashOrange, fontSize = 13.sp)
                }
            }
        }

        if (recent.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(GashBackground_GRAY)
                    .padding(vertical = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.weighing_recent_empty),
                    fontSize = 13.sp,
                    color = GashTextSecondary
                )
            }
        } else {
            val cardShape = RoundedCornerShape(20.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .border(1.dp, GashBorder, cardShape)
                    .background(GashBackground_WHITE)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                recent.forEachIndexed { index, record ->
                    if (index > 0) HorizontalDivider(color = GashBorder)
                    RecordRow(
                        position = state.sessionCount - index,
                        record = record,
                        highlight = index == 0,
                        trailing = if (index == 0 && !state.isRemeasuring) {
                            {
                                OutlinedButton(
                                    onClick = onRemeasure,
                                    shape = RoundedCornerShape(50),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    modifier = Modifier.heightIn(min = 30.dp)
                                ) {
                                    Text(stringResource(R.string.weighing_remeasure_button), fontSize = 12.sp, color = GashGreen)
                                }
                            }
                        } else null
                    )
                }
            }
        }
    }
}

@Composable
private fun RecordRow(
    position: Int,
    record: WeighingRecord,
    highlight: Boolean = false,
    trailing: (@Composable () -> Unit)? = null
) {
    val locale = rememberWeighingLocale()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(
                    if (highlight) GashGreen.copy(alpha = 0.14f) else GashBackground_GRAY,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = formatWeightCount(position, locale),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (highlight) GashGreen else GashTextSecondary
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = animalLabel(record.tags, record.rfidCode),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = GashTextPrimary
            )
            Text(text = formatTime(record.recordedAt, locale), fontSize = 11.sp, color = GashTextSecondary)
        }
        if (trailing != null) {
            trailing()
            Spacer(Modifier.width(10.dp))
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = formatWeight(record.weightKg, locale, decimals = 2),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = GashGreen
            )
            Text(
                text = " " + stringResource(R.string.weighing_unit_kg),
                fontSize = 11.sp,
                color = GashTextSecondary,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeighingRecordsSheet(
    state: WeighingUiState,
    onDismiss: () -> Unit
) {
    val locale = rememberWeighingLocale()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
            Text(
                text = stringResource(R.string.weighing_all_title, formatWeightCount(state.sessionCount, locale)),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            if (state.records.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.weighing_recent_empty), color = GashTextSecondary)
                }
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 520.dp)) {
                    itemsIndexed(state.records, key = { _, record -> record.id }) { index, record ->
                        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                            RecordRow(position = state.sessionCount - index, record = record)
                        }
                        HorizontalDivider(color = GashBorder, modifier = Modifier.padding(horizontal = 20.dp))
                    }
                }
            }
        }
    }
}
