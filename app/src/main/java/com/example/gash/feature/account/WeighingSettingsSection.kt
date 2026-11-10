package com.example.gash.feature.account

import android.content.pm.ApplicationInfo
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gash.R
import com.example.gash.core.share.shareFile
import com.example.gash.feature.weight.WeighingSettingsContent
import com.example.gash.feature.weight.WeighingSettingsViewModel
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun WeighingSettingsSection(
    viewModel: WeighingSettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var expanded by remember { mutableStateOf(false) }

    SectionTitle(title = stringResource(R.string.weighing_settings_title))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.weighing_settings_section_hint),
                    fontSize = 13.sp,
                    color = GashTextSecondary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(
                        if (expanded) R.string.weighing_settings_collapse else R.string.weighing_settings_expand
                    ),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = GashGreen
                )
            }

            if (expanded) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    WeighingSettingsContent(
                        settings = settings,
                        onUpdate = viewModel::update,
                        onReset = viewModel::resetToDefaults
                    )
                }
            }

            DebugLogShare(viewModel)
        }
    }
}

@Composable
private fun DebugLogShare(viewModel: WeighingSettingsViewModel) {
    val context = LocalContext.current
    val debuggable = remember {
        (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }
    if (!debuggable) return

    val scope = rememberCoroutineScope()
    val noLogMessage = stringResource(R.string.debug_log_empty)
    val chooserTitle = stringResource(R.string.debug_log_share)

    Column(
        modifier = Modifier.padding(top = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalDivider()
        OutlinedButton(
            onClick = {
                scope.launch {
                    val file = withContext(Dispatchers.IO) { viewModel.exportLog() }
                    if (file == null) {
                        Toast.makeText(context, noLogMessage, Toast.LENGTH_SHORT).show()
                    } else {
                        shareFile(context, file.absolutePath, "text/plain", chooserTitle)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = chooserTitle, color = GashGreen)
        }
    }
}
