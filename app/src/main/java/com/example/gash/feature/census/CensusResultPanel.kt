package com.example.gash.feature.census

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextPrimary

@Composable
fun CensusResultPanel(state: CensusUiState, actions: CensusActions) {
    val locale = rememberCensusLocale()

    Column(modifier = Modifier.fillMaxSize()) {
        CensusHeader(
            title = stringResource(R.string.census_result_title),
            subtitle = stringResource(R.string.census_header_subtitle, state.herdName),
            onBack = actions.onDone
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CensusCounterRing(
                scanned = state.scannedCount,
                present = state.presentCount,
                surplus = state.surplusCount,
                absent = state.absentCount,
                modifier = Modifier.fillMaxWidth(0.72f).widthIn(max = 290.dp)
            )

            Spacer(Modifier.height(26.dp))

            CensusStatsBar(
                present = state.presentCount,
                absent = state.absentCount,
                surplus = state.surplusCount,
                onStatClick = actions.onStatClick
            )

            Spacer(Modifier.height(18.dp))

            ResultBanner(
                ok = !state.hasDiscrepancy,
                summary = stringResource(
                    R.string.census_result_summary,
                    formatCount(state.presentCount, locale),
                    formatCount(state.expectedCount, locale)
                ),
                detail = stringResource(
                    if (state.hasDiscrepancy) R.string.census_result_discrepancy else R.string.census_result_ok
                )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = actions.onShowClick,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.weight(1f).height(56.dp)
            ) {
                Text(stringResource(R.string.census_btn_show), color = GashGreen, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = actions.onDone,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GashGreen, contentColor = Color.White),
                modifier = Modifier.weight(2f).height(56.dp)
            ) {
                Text(stringResource(R.string.census_btn_done), fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ResultBanner(ok: Boolean, summary: String, detail: String) {
    val accent = if (ok) GashGreen else GashOrange
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(accent.copy(alpha = 0.12f))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(accent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (ok) Icons.Filled.Check else Icons.Filled.Warning,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = summary, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = GashTextPrimary)
            Text(text = detail, fontSize = 13.sp, color = GashTextPrimary.copy(alpha = 0.75f))
        }
    }
}
