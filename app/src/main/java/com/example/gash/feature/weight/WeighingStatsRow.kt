package com.example.gash.feature.weight

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

@Composable
fun WeighingStatsRow(state: WeighingUiState, modifier: Modifier = Modifier) {
    val locale = rememberWeighingLocale()
    val herdTotal = state.herdAnimalCount
    val weighed = state.weighedInHerdCount

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatTile(
            label = stringResource(R.string.weighing_stat_weighed),
            value = if (herdTotal > 0) {
                stringResource(
                    R.string.weighing_stat_weighed_of,
                    formatWeightCount(weighed, locale),
                    formatWeightCount(herdTotal, locale)
                )
            } else {
                formatWeightCount(state.sessionCount, locale)
            },
            progress = if (herdTotal > 0) weighed.toFloat() / herdTotal else null,
            modifier = Modifier.weight(1.25f)
        )
        StatTile(
            label = stringResource(R.string.weighing_stat_total),
            value = formatWeight(state.sessionTotalKg, locale),
            modifier = Modifier.weight(1f)
        )
        StatTile(
            label = stringResource(R.string.weighing_stat_average),
            value = formatWeight(state.sessionAverageKg, locale),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    progress: Float? = null
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(GashBackground_GRAY)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = label, fontSize = 11.sp, color = GashTextSecondary)
        Spacer(Modifier.height(2.dp))
        Text(text = value, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = GashTextPrimary)
        if (progress != null) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)),
                color = GashGreen,
                trackColor = GashGreen.copy(alpha = 0.15f)
            )
        }
    }
}
