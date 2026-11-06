package com.example.gash.feature.census

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.rfid.RfidConnectionState
import com.example.gash.domain.model.CensusMode
import com.example.gash.ui.theme.GashBackground_WHITE
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary

@Composable
fun CensusModeSelect(
    herdName: String,
    connection: RfidConnectionState,
    isBusy: Boolean,
    onBack: () -> Unit,
    onConnectionClick: () -> Unit,
    onModeSelected: (CensusMode) -> Unit
) {
    val connected = connection is RfidConnectionState.Connected

    Column(modifier = Modifier.fillMaxSize()) {
        CensusHeader(
            title = stringResource(R.string.census_title),
            subtitle = stringResource(R.string.census_header_subtitle, herdName),
            onBack = onBack
        ) {
            CensusConnectionChip(connection = connection, onClick = onConnectionClick)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.census_mode_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = GashTextPrimary
            )

            if (!connected) {
                ConnectionNotice(onRetry = onConnectionClick)
            }

            ModeCard(
                icon = Icons.Filled.DateRange,
                accent = GashGreen,
                title = stringResource(R.string.census_mode_last_title),
                description = stringResource(R.string.census_mode_last_desc),
                dimmed = !connected,
                enabled = !isBusy,
                onClick = { onModeSelected(CensusMode.DEVICE_LAST) }
            )

            ModeCard(
                icon = Icons.Filled.PlayArrow,
                accent = GashOrange,
                title = stringResource(R.string.census_mode_new_title),
                description = stringResource(R.string.census_mode_new_desc),
                dimmed = !connected,
                enabled = !isBusy,
                onClick = { onModeSelected(CensusMode.NEW) }
            )
        }
    }
}

@Composable
private fun ModeCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    description: String,
    dimmed: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (dimmed) 0.55f else 1f)
            .shadow(4.dp, shape)
            .clip(shape)
            .background(GashBackground_WHITE)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(18.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(accent.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = GashTextPrimary)
            Text(text = description, fontSize = 13.sp, lineHeight = 21.sp, color = GashTextSecondary)
        }
    }
}

@Composable
private fun ConnectionNotice(onRetry: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(GashOrange.copy(alpha = 0.14f))
            .padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = null,
            tint = GashOrange,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.census_mode_need_connection),
            fontSize = 13.sp,
            color = GashTextPrimary,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onRetry) {
            Text(stringResource(R.string.census_btn_connect), color = GashOrange, fontWeight = FontWeight.Bold)
        }
    }
}
