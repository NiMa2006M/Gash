package com.example.gash.feature.weight

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.domain.model.RfidReaderType
import com.example.gash.domain.model.WeighingSettings
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashTextPrimary
import com.example.gash.ui.theme.GashTextSecondary


@Composable
fun WeighingSettingsContent(
    settings: WeighingSettings,
    onUpdate: ((WeighingSettings) -> WeighingSettings) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
    onCalibrate: (() -> Unit)? = null,
    isCalibrating: Boolean = false
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {

        GroupTitle(stringResource(R.string.weighing_settings_group_params))
        FloatField(
            label = stringResource(R.string.weighing_settings_min_weight),
            value = settings.minAnimalWeightKg, min = 0.5f, max = 500f
        ) { v -> onUpdate { it.copy(minAnimalWeightKg = v) } }
        FloatField(
            label = stringResource(R.string.weighing_settings_tolerance),
            value = settings.toleranceKg, min = 0.1f, max = 100f
        ) { v -> onUpdate { it.copy(toleranceKg = v) } }
        FloatField(
            label = stringResource(R.string.weighing_settings_average_seconds),
            value = settings.averageSeconds, min = 0.5f, max = 10f
        ) { v -> onUpdate { it.copy(averageSeconds = v) } }
        FloatField(
            label = stringResource(R.string.weighing_settings_sample_rate),
            value = settings.samplesPerSecond, min = 1f, max = 100f,
            supporting = stringResource(R.string.weighing_settings_sample_rate_hint)
        ) { v -> onUpdate { it.copy(samplesPerSecond = v) } }

        if (onCalibrate != null) {
            OutlinedButton(
                onClick = onCalibrate,
                enabled = !isCalibrating,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isCalibrating) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = GashGreen)
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.weighing_settings_calibrating), color = GashGreen)
                } else {
                    Text(stringResource(R.string.weighing_settings_calibrate), color = GashGreen)
                }
            }
        }

        IntField(
            label = stringResource(R.string.weighing_settings_tag_wait),
            value = settings.tagWaitSeconds, min = 0, max = 60,
            supporting = stringResource(R.string.weighing_settings_tag_wait_hint)
        ) { v -> onUpdate { it.copy(tagWaitSeconds = v) } }
        IntField(
            label = stringResource(R.string.weighing_settings_recent_count),
            value = settings.recentRecordsCount, min = 1, max = 20
        ) { v -> onUpdate { it.copy(recentRecordsCount = v) } }

        GroupTitle(stringResource(R.string.weighing_settings_group_reader))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.weighing_settings_rfid_enabled),
                fontSize = 14.sp,
                color = GashTextPrimary,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = settings.rfidEnabled,
                onCheckedChange = { checked -> onUpdate { it.copy(rfidEnabled = checked) } }
            )
        }
        if (settings.rfidEnabled) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RfidReaderType.entries.forEach { type ->
                    ReaderTypeChip(
                        label = type.name,
                        selected = type == settings.rfidReader,
                        onClick = { onUpdate { it.copy(rfidReader = type) } }
                    )
                }
            }
        }

        GroupTitle(stringResource(R.string.weighing_settings_group_network))
        Text(
            text = stringResource(R.string.weighing_settings_network_hint),
            fontSize = 12.sp,
            lineHeight = 19.sp,
            color = GashTextSecondary
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IntField(
                label = stringResource(R.string.weighing_settings_scale_octet),
                value = settings.scaleLastOctet, min = 1, max = 254,
                modifier = Modifier.weight(1f)
            ) { v -> onUpdate { it.copy(scaleLastOctet = v) } }
            IntField(
                label = stringResource(R.string.weighing_settings_scale_port),
                value = settings.scalePort, min = 1, max = 65535,
                modifier = Modifier.weight(1f)
            ) { v -> onUpdate { it.copy(scalePort = v) } }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IntField(
                label = stringResource(R.string.weighing_settings_rfid_octet),
                value = settings.rfidLastOctet, min = 1, max = 254,
                modifier = Modifier.weight(1f)
            ) { v -> onUpdate { it.copy(rfidLastOctet = v) } }
            IntField(
                label = stringResource(R.string.weighing_settings_rfid_port),
                value = settings.rfidPort, min = 1, max = 65535,
                modifier = Modifier.weight(1f)
            ) { v -> onUpdate { it.copy(rfidPort = v) } }
        }

        OutlinedButton(
            onClick = onReset,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.weighing_settings_reset), color = GashTextSecondary)
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun GroupTitle(text: String) {
    Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = GashGreen)
}

@Composable
private fun ReaderTypeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        fontSize = 13.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        color = if (selected) Color.White else GashTextPrimary,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) GashGreen else GashBackground_GRAY)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

private fun plain(value: Float): String =
    if (value == value.toInt().toFloat()) value.toInt().toString() else value.toString()

@Composable
private fun FloatField(
    label: String,
    value: Float,
    min: Float,
    max: Float,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    onValid: (Float) -> Unit
) {
    var text by remember { mutableStateOf(plain(value)) }
    LaunchedEffect(value) {
        if (normalizeDigits(text).toFloatOrNull() != value) text = plain(value)
    }
    val parsed = normalizeDigits(text).toFloatOrNull()
    OutlinedTextField(
        value = text,
        onValueChange = { input ->
            text = input
            val number = normalizeDigits(input).toFloatOrNull()
            if (number != null && number in min..max) onValid(number)
        },
        label = { Text(label) },
        supportingText = supporting?.let { { Text(it) } },
        isError = parsed == null || parsed !in min..max,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun IntField(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    onValid: (Int) -> Unit
) {
    var text by remember { mutableStateOf(value.toString()) }
    LaunchedEffect(value) {
        if (normalizeDigits(text).toIntOrNull() != value) text = value.toString()
    }
    val parsed = normalizeDigits(text).toIntOrNull()
    OutlinedTextField(
        value = text,
        onValueChange = { input ->
            text = input
            val number = normalizeDigits(input).toIntOrNull()
            if (number != null && number in min..max) onValid(number)
        },
        label = { Text(label) },
        supportingText = supporting?.let { { Text(it) } },
        isError = parsed == null || parsed !in min..max,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier.fillMaxWidth()
    )
}
