package com.example.gash.feature.weight

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.weighing.WeighingEngine
import com.example.gash.domain.model.HerdMatch
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashBackground_WHITE
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashDanger_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary
import kotlin.math.abs

@Composable
fun WeighingAnimalCard(state: WeighingUiState, modifier: Modifier = Modifier) {
    val locale = rememberWeighingLocale()
    val shape = RoundedCornerShape(22.dp)
    val animal = state.animal

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(3.dp, shape)
            .clip(shape)
            .background(GashBackground_WHITE)
            .animateContentSize()
    ) {
        if (animal == null) {
            EmptyAnimalContent(state)
            return@Column
        }

        val label = animalLabel(animal.tags, animal.rfidCode)
        val accent = when {
            animal.isUnknown || animal.isExpired -> GashDanger_RED
            animal.herdMatch == HerdMatch.IN_HERD -> GashGreen
            else -> GashOrange
        }
        val (chipText, chipColor) = when {
            animal.isUnknown -> stringResource(R.string.weighing_chip_unknown) to GashDanger_RED
            animal.isExpired -> stringResource(R.string.weighing_chip_expired) to GashDanger_RED
            animal.herdMatch == HerdMatch.IN_HERD -> stringResource(R.string.weighing_chip_in_herd) to GashGreen
            animal.herdMatch == HerdMatch.OTHER_HERD -> stringResource(R.string.weighing_chip_other_herd) to GashOrange
            else -> stringResource(R.string.weighing_chip_no_herd) to GashOrange
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(46.dp).background(accent.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label.firstOrNull()?.toString().orEmpty(),
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(text = label, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GashTextPrimary)
                if (!animal.rfidCode.isNullOrBlank() && animal.rfidCode != label) {
                    Text(text = animal.rfidCode, fontSize = 12.sp, color = GashTextSecondary)
                }
            }
            Text(
                text = chipText,
                color = chipColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(chipColor.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        // --- مقایسه با وزن قبلی ---
        val previous = animal.previousWeightKg
        if (previous == null) {
            Text(
                text = stringResource(R.string.weighing_no_previous),
                fontSize = 12.sp,
                color = GashTextSecondary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
            )
        } else {
            val final = state.finalWeightKg
            val delta = final?.let { it - previous }
            val daily = if (final != null && animal.previousWeightRecordedAt != null) {
                calculateDailyWeightChange(final, previous, animal.previousWeightRecordedAt)
            } else null

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(GashBackground_GRAY)
                    .height(IntrinsicSize.Min)
                    .padding(vertical = 10.dp)
            ) {
                CompareCell(
                    label = stringResource(R.string.weighing_previous_weight),
                    value = formatWeight(previous, locale),
                    valueColor = GashTextPrimary,
                    sub = animal.previousWeightRecordedAt?.let { formatWeightDate(it, locale) },
                    modifier = Modifier.weight(1f)
                )
                CellDivider()
                CompareCell(
                    label = stringResource(R.string.weighing_change_label),
                    value = delta?.let { (if (it >= 0) "▲ " else "▼ ") + formatWeight(abs(it), locale) } ?: "—",
                    valueColor = delta?.let { if (it >= 0) GashGreen else GashDanger_RED } ?: GashTextSecondary,
                    sub = if (delta != null) stringResource(R.string.weighing_unit_kg) else null,
                    modifier = Modifier.weight(1f)
                )
                CellDivider()
                CompareCell(
                    label = stringResource(R.string.weighing_daily_label),
                    value = daily?.let { (if (it >= 0) "+" else "−") + formatWeight(abs(it), locale, decimals = 2) } ?: "—",
                    valueColor = daily?.let { if (it >= 0) GashGreen else GashDanger_RED } ?: GashTextSecondary,
                    sub = if (daily != null) stringResource(R.string.weighing_unit_kg_per_day) else null,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CompareCell(
    label: String,
    value: String,
    valueColor: Color,
    sub: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = label, fontSize = 11.sp, color = GashTextSecondary)
        Text(text = value, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = valueColor)
        Text(text = sub.orEmpty(), fontSize = 10.sp, color = GashTextSecondary, textAlign = TextAlign.Center)
    }
}

@Composable
private fun CellDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
            .background(GashBorder)
    )
}

@Composable
private fun EmptyAnimalContent(state: WeighingUiState) {
    val waiting = state.stage == WeighingEngine.Stage.WAITING_ID
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        PulsingDot(color = if (waiting) GashOrange else GashTextSecondary, active = waiting)
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(if (waiting) R.string.weighing_animal_waiting else R.string.weighing_animal_empty),
            color = GashTextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}