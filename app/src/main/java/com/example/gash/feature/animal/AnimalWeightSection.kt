package com.example.gash.feature.animal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.common.formatDate
import com.example.gash.domain.model.WeightEntry
import com.example.gash.domain.model.WeightRecord
import com.example.gash.domain.model.WeightSummary
import com.example.gash.feature.weight.formatWeight
import com.example.gash.feature.weight.rememberWeighingLocale
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashDanger_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary
import kotlin.math.roundToInt

private const val COLLAPSED_RECORD_COUNT = 4

@Composable
fun AnimalWeightSection(
    summary: WeightSummary,
    history: List<WeightRecord>,
    entries: List<WeightEntry>,
    canRecord: Boolean,
    onRecordClick: () -> Unit,
    onDeleteClick: (WeightRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = rememberWeighingLocale()
    var expanded by rememberSaveable { mutableStateOf(false) }

    AnimalSectionCard(
        title = stringResource(R.string.animal_detail_weight_history_title),
        modifier = modifier,
        action = if (canRecord) {
            {
                FilledTonalButton(
                    onClick = onRecordClick,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = GashGreen.copy(alpha = 0.14f),
                        contentColor = GashGreen
                    ),
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(
                        text = stringResource(R.string.animal_detail_record_weight_button),
                        modifier = Modifier.padding(start = 6.dp),
                        fontSize = 13.sp
                    )
                }
            }
        } else null
    ) {
        if (summary.recordCount == 0) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(R.drawable.icon_weight_chart),
                    contentDescription = null,
                    tint = GashGreen,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.animal_detail_weight_empty),
                    color = GashTextSecondary,
                    fontSize = 13.sp
                )
            }
            return@AnimalSectionCard
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryTile(
                label = stringResource(R.string.animal_detail_weight_stat_latest),
                value = summary.latest?.let {
                    stringResource(R.string.animal_detail_weight_value_kg, formatWeight(it.weightKg, locale))
                } ?: "-",
                modifier = Modifier.weight(1f)
            )
            SummaryTile(
                label = stringResource(R.string.animal_detail_weight_stat_change),
                value = summary.totalChangeKg?.let {
                    stringResource(R.string.animal_detail_weight_value_kg, formatSignedKg(it, locale))
                } ?: "-",
                valueColor = summary.totalChangeKg.toDeltaColor(),
                modifier = Modifier.weight(1f)
            )
            SummaryTile(
                label = stringResource(R.string.animal_detail_weight_stat_adg),
                value = summary.averageDailyGainKg?.let {
                    stringResource(R.string.animal_detail_weight_value_kg_per_day, formatSigned2(it, locale))
                } ?: "-",
                valueColor = summary.averageDailyGainKg.toDeltaColor(),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))
        WeightHistoryChart(history = history)

        Spacer(Modifier.height(4.dp))
        HorizontalDivider(color = GashBorder)

        val visible = if (expanded) entries else entries.take(COLLAPSED_RECORD_COUNT)
        visible.forEachIndexed { index, entry ->
            WeightRecordRow(
                entry = entry,
                isLatest = index == 0,
                canDelete = canRecord,
                onDeleteClick = { onDeleteClick(entry.record) }
            )
            if (index < visible.lastIndex) HorizontalDivider(color = GashBorder.copy(alpha = 0.6f))
        }

        if (entries.size > COLLAPSED_RECORD_COUNT) {
            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (expanded) stringResource(R.string.common_show_less)
                    else stringResource(R.string.common_show_all, entries.size),
                    color = GashGreen,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun SummaryTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = GashTextPrimary
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(GashBorder.copy(alpha = 0.35f))
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = valueColor,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(3.dp))
        Text(text = label, color = GashTextSecondary, fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun WeightRecordRow(
    entry: WeightEntry,
    isLatest: Boolean,
    canDelete: Boolean,
    onDeleteClick: () -> Unit
) {
    val locale = rememberWeighingLocale()
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(
                    R.string.animal_detail_weight_value_kg,
                    formatWeight(entry.record.weightKg, locale)
                ),
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = GashTextPrimary
            )
            Text(
                text = formatDate(entry.record.recordedAt, locale),
                fontSize = 12.sp,
                color = GashTextSecondary
            )
        }

        if (isLatest) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(GashOrange.copy(alpha = 0.16f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = stringResource(R.string.animal_detail_weight_stat_latest),
                    fontSize = 11.sp,
                    color = GashTextPrimary
                )
            }
            Spacer(Modifier.size(8.dp))
        }

        entry.deltaKg?.let { delta ->
            Text(
                text = formatSignedKg(delta, locale),
                color = delta.toDeltaColor(),
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp
            )
        }

        if (canDelete) {
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.common_btn_delete),
                    tint = GashTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else {
            Spacer(Modifier.size(12.dp))
        }
    }
}

private fun Double?.toDeltaColor(): Color = when {
    this == null -> GashTextPrimary
    this > 0.04 -> GashGreen
    this < -0.04 -> GashDanger_RED
    else -> GashTextSecondary
}

private fun formatSigned2(value: Double, locale: java.util.Locale): String {
    val symbols = java.text.DecimalFormatSymbols.getInstance(locale)
    val rounded = (value * 100).roundToInt() / 100.0
    if (rounded == 0.0) return "\u200E" + java.text.DecimalFormat("0.00", symbols).format(0.0)
    return "\u200E" + java.text.DecimalFormat("+0.00;-0.00", symbols).format(rounded)
}
