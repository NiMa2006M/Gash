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
import com.example.gash.domain.model.AnimalVaccination
import com.example.gash.feature.vaccination.labelRes
import com.example.gash.feature.weight.formatWeightCount
import com.example.gash.feature.weight.rememberWeighingLocale
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

private const val COLLAPSED_VACCINE_COUNT = 3

/** Every vaccine shot this animal has received, newest first. */
@Composable
fun AnimalVaccinationCard(
    vaccinations: List<AnimalVaccination>,
    modifier: Modifier = Modifier
) {
    val locale = rememberWeighingLocale()
    var expanded by rememberSaveable { mutableStateOf(false) }

    AnimalSectionCard(
        title = stringResource(R.string.animal_detail_vaccines_title),
        modifier = modifier,
        badge = vaccinations.takeIf { it.isNotEmpty() }?.let { formatWeightCount(it.size, locale) }
    ) {
        if (vaccinations.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(R.drawable.gash_home_icon_vaccination),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.animal_detail_vaccines_empty),
                    color = GashTextSecondary,
                    fontSize = 13.sp
                )
            }
            return@AnimalSectionCard
        }

        Spacer(Modifier.height(6.dp))
        val visible = if (expanded) vaccinations else vaccinations.take(COLLAPSED_VACCINE_COUNT)
        visible.forEachIndexed { index, shot ->
            VaccinationRow(shot)
            if (index < visible.lastIndex) HorizontalDivider(color = GashBorder.copy(alpha = 0.6f))
        }

        if (vaccinations.size > COLLAPSED_VACCINE_COUNT) {
            TextButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (expanded) stringResource(R.string.common_show_less)
                    else stringResource(R.string.common_show_all, vaccinations.size),
                    color = GashGreen,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun VaccinationRow(shot: AnimalVaccination) {
    val locale = rememberWeighingLocale()
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 5.dp)
                .size(10.dp)
                .background(GashGreen, CircleShape)
        )
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = shot.vaccineTypeName,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = GashTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = formatDate(shot.recordedAt, locale),
                    fontSize = 12.sp,
                    color = GashTextSecondary
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DetailChip(stringResource(shot.injectionSite.labelRes()))
                shot.doseMl?.let {
                    DetailChip(stringResource(R.string.vaccination_dose_value, formatDoseMl(it, locale)))
                }
            }
            shot.operatorName?.takeIf { it.isNotBlank() }?.let {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.animal_detail_vaccine_operator, it),
                    fontSize = 12.sp,
                    color = GashTextSecondary
                )
            }
        }
    }
}

@Composable
private fun DetailChip(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(GashGreen.copy(alpha = 0.10f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(text = text, fontSize = 11.sp, color = GashGreen, fontWeight = FontWeight.Medium)
    }
}
