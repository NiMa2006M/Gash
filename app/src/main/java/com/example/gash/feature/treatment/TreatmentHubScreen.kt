package com.example.gash.feature.treatment

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gash.R
import com.example.gash.core.operation.OperationHeader
import com.example.gash.feature.weight.formatWeightCount
import com.example.gash.feature.weight.rememberWeighingLocale
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashSurface
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

@Composable
fun TreatmentHubRoute(
    onBack: () -> Unit,
    onGroupClick: () -> Unit,
    onIndividualClick: () -> Unit,
    onHistoryClick: () -> Unit,
    viewModel: TreatmentHubViewModel = hiltViewModel()
) {
    val seeds = rememberTreatmentSeeds()
    val historyCount by viewModel.historyCount.collectAsStateWithLifecycle()
    val locale = rememberWeighingLocale()
    LaunchedEffect(seeds) { viewModel.seedDefaults(seeds) }

    Column(modifier = Modifier.fillMaxSize().background(GashBackground_GRAY)) {
        OperationHeader(
            title = stringResource(R.string.treatment_title),
            subtitle = stringResource(R.string.treatment_hub_subtitle),
            iconRes = R.drawable.gash_home_icon_treatment,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HubCard(
                titleRes = R.string.treatment_hub_individual,
                descriptionRes = R.string.treatment_hub_individual_desc,
                iconRes = R.drawable.icon_treatment_individual,
                onClick = onIndividualClick
            )
            HubCard(
                titleRes = R.string.treatment_hub_group,
                descriptionRes = R.string.treatment_hub_group_desc,
                iconRes = R.drawable.icon_treatment_group,
                onClick = onGroupClick
            )
            HubCard(
                titleRes = R.string.treatment_hub_history,
                descriptionRes = R.string.treatment_hub_history_desc,
                iconRes = R.drawable.icon_treatment_history,
                badge = historyCount.takeIf { it > 0 }?.let { formatWeightCount(it, locale) },
                onClick = onHistoryClick
            )
        }
    }
}

@Composable
private fun HubCard(
    @StringRes titleRes: Int,
    @StringRes descriptionRes: Int,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    badge: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(GashSurface, RoundedCornerShape(18.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(52.dp).background(GashGreen.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = GashGreen,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(titleRes),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = GashTextPrimary
            )
            Spacer(Modifier.size(4.dp))
            Text(
                text = stringResource(descriptionRes),
                fontSize = 12.sp,
                color = GashTextSecondary
            )
        }
        if (badge != null) {
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .background(GashGreen.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(text = badge, color = GashGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}
