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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.common.formatDate
import com.example.gash.domain.model.AnimalTreatment
import com.example.gash.domain.model.TreatmentKind
import com.example.gash.feature.treatment.labelRes
import com.example.gash.feature.weight.formatWeightCount
import com.example.gash.feature.weight.rememberWeighingLocale
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

private const val COLLAPSED_TREATMENT_COUNT = 3

@Composable
fun AnimalTreatmentCard(
    treatments: List<AnimalTreatment>,
    modifier: Modifier = Modifier
) {
    val locale = rememberWeighingLocale()
    var expanded by rememberSaveable { mutableStateOf(false) }

    AnimalSectionCard(
        title = stringResource(R.string.animal_detail_treatments_title),
        modifier = modifier,
        badge = treatments.takeIf { it.isNotEmpty() }?.let { formatWeightCount(it.size, locale) }
    ) {
        if (treatments.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(R.drawable.gash_home_icon_treatment),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.animal_detail_treatments_empty),
                    color = GashTextSecondary,
                    fontSize = 13.sp
                )
            }
            return@AnimalSectionCard
        }

        Spacer(Modifier.height(6.dp))
        val visible = if (expanded) treatments else treatments.take(COLLAPSED_TREATMENT_COUNT)
        visible.forEachIndexed { index, treatment ->
            TreatmentRow(treatment)
            if (index < visible.lastIndex) HorizontalDivider(color = GashBorder.copy(alpha = 0.6f))
        }

        if (treatments.size > COLLAPSED_TREATMENT_COUNT) {
            TextButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (expanded) stringResource(R.string.common_show_less)
                    else stringResource(R.string.common_show_all, treatments.size),
                    color = GashGreen,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun TreatmentRow(treatment: AnimalTreatment) {
    val locale = rememberWeighingLocale()
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 5.dp)
                .size(10.dp)
                .background(GashOrange, CircleShape)
        )
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = treatment.diseaseName,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = GashTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = formatDate(treatment.treatedAt, locale),
                    fontSize = 12.sp,
                    color = GashTextSecondary
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(text = treatment.treatmentName, fontSize = 13.sp, color = GashTextPrimary)

            val chips = listOfNotNull(
                treatment.dosageText,
                treatment.durationDays?.let {
                    stringResource(R.string.treatment_duration_days, formatWeightCount(it, locale))
                },
                if (treatment.kind == TreatmentKind.GROUP) stringResource(TreatmentKind.GROUP.labelRes()) else null
            )
            if (chips.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    chips.forEach { TreatmentChip(it) }
                }
            }
            treatment.notes?.let {
                Spacer(Modifier.height(4.dp))
                Text(text = it, fontSize = 12.sp, color = GashTextSecondary)
            }
        }
    }
}

@Composable
private fun TreatmentChip(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(GashGreen.copy(alpha = 0.10f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(text = text, fontSize = 11.sp, color = GashGreen, fontWeight = FontWeight.Medium)
    }
}
