package com.example.gash.feature.weight

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import com.example.gash.ui.theme.GashTextSecondary
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gash.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeighingSettingsSheet(
    onCalibrate: () -> Unit,
    isCalibrating: Boolean,
    onDismiss: () -> Unit,
    onImportClick: (() -> Unit)? = null,
    viewModel: WeighingSettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = stringResource(R.string.weighing_settings_title),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            WeighingSettingsContent(
                settings = settings,
                onUpdate = viewModel::update,
                onReset = viewModel::resetToDefaults,
                onCalibrate = onCalibrate,
                isCalibrating = isCalibrating
            )

            if (onImportClick != null) {
                var advancedOpen by rememberSaveable { mutableStateOf(false) }
                Spacer(Modifier.height(20.dp))
                Text(
                    text = stringResource(
                        if (advancedOpen) R.string.weighing_settings_advanced_open
                        else R.string.weighing_settings_advanced_closed
                    ),
                    fontSize = 12.sp,
                    color = GashTextSecondary,
                    modifier = Modifier
                        .clickable { advancedOpen = !advancedOpen }
                        .padding(vertical = 8.dp)
                )
                if (advancedOpen) {
                    Text(
                        text = stringResource(R.string.weighing_import_advanced_hint),
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                        color = GashTextSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    OutlinedButton(
                        onClick = onImportClick,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.weighing_import_button)) }
                }
            }
        }
    }
}
