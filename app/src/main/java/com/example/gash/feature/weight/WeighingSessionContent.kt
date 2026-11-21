package com.example.gash.feature.weight

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.ui.theme.GashGreen

data class WeighingActions(
    val onHerdSelected: (Long) -> Unit,
    val onSettingsClick: () -> Unit,
    val onManualClick: () -> Unit,
    val onFinishClick: () -> Unit,
    val onShowAllRecords: () -> Unit,
    val onRemeasure: () -> Unit,
    val onCancelRemeasure: () -> Unit
)

@Composable
fun WeighingSessionContent(state: WeighingUiState, actions: WeighingActions) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WeighingStatusBar(state = state, onSettingsClick = actions.onSettingsClick)
            WeighingScaleCard(state = state)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            WeighingAnimalCard(state = state)
            WeighingStatsRow(state = state)
            WeighingRecentRecords(
                state = state,
                onShowAll = actions.onShowAllRecords,
                onRemeasure = actions.onRemeasure,
                onCancelRemeasure = actions.onCancelRemeasure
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
                onClick = actions.onManualClick,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).height(52.dp)
            ) {
                Text(stringResource(R.string.weighing_btn_manual), color = GashGreen, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = actions.onFinishClick,
                enabled = !state.isBusy,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GashGreen, contentColor = Color.White),
                modifier = Modifier.weight(1.4f).height(52.dp)
            ) {
                Text(stringResource(R.string.weighing_btn_finish), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
