package com.example.gash.feature.census

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

@Composable
fun CensusFailedPanel(state: CensusUiState, actions: CensusActions) {
    val messageRes = when (state.failure) {
        FetchFailure.NOT_CONNECTED -> R.string.census_failed_not_connected
        FetchFailure.NO_RESPONSE -> R.string.census_failed_no_response
        FetchFailure.UNREADABLE -> R.string.census_failed_unreadable
        FetchFailure.SAVE_FAILED -> R.string.census_failed_save
        FetchFailure.INTERRUPTED, null -> R.string.census_failed_interrupted
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CensusHeader(
            title = stringResource(R.string.census_title),
            subtitle = stringResource(R.string.census_header_subtitle, state.herdName),
            onBack = actions.onBack
        ) {
            CensusConnectionChip(connection = state.connection, onClick = actions.onConnectionClick)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(104.dp).background(GashOrange.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = GashOrange,
                    modifier = Modifier.size(52.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.census_failed_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = GashTextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(messageRes),
                fontSize = 14.sp,
                lineHeight = 23.sp,
                color = GashTextSecondary,
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = actions.onRetryFetch,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GashGreen, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(stringResource(R.string.census_btn_retry), fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = actions.onCancelClick) {
                Text(stringResource(R.string.census_btn_cancel), color = GashTextSecondary, fontSize = 13.sp)
            }
        }
    }
}
