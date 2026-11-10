package com.example.gash.feature.weight

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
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
import com.example.gash.core.rfid.RfidConnectionState
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashDanger_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

@Composable
fun WeighingStatusBar(
    state: WeighingUiState,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = rememberWeighingLocale()

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = state.herdName,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = GashTextPrimary,
            modifier = Modifier.weight(1f)
        )

        LinkChip(label = stringResource(R.string.weighing_chip_scale), connection = state.scaleState)

        if (state.settings.rfidEnabled) {
            LinkChip(label = stringResource(R.string.weighing_chip_reader), connection = state.rfidState)
        } else {
            Text(
                text = stringResource(R.string.weighing_chip_manual_only),
                fontSize = 11.sp,
                color = GashTextSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(GashBackground_GRAY)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        state.batteryPercent?.let { percent ->
            Text(
                text = stringResource(R.string.weighing_chip_battery, formatWeightCount(percent, locale)),
                fontSize = 11.sp,
                color = if (percent < 20) GashDanger_RED else GashTextSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(GashBackground_GRAY)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(GashBackground_GRAY)
                .clickable(onClick = onSettingsClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = stringResource(R.string.weighing_settings_title),
                tint = GashTextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun LinkChip(label: String, connection: RfidConnectionState) {
    val dot: Color = when (connection) {
        is RfidConnectionState.Connected -> GashGreen
        is RfidConnectionState.Connecting -> GashOrange
        else -> GashDanger_RED
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(GashBackground_GRAY)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(8.dp).background(dot, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(text = label, fontSize = 11.sp, color = GashTextPrimary)
    }
}
