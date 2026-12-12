package com.example.gash.feature.account

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gash.R
import com.example.gash.core.rfid.RfidConnectionState
import com.example.gash.core.share.shareFile
import com.example.gash.ui.theme.GashBackground_GRAY
import com.example.gash.ui.theme.GashBorder
import com.example.gash.ui.theme.GashError_RED
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashOrange
import com.example.gash.ui.theme.GashTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReaderDebugSection(
    viewModel: ReaderDebugViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var expanded by remember { mutableStateOf(false) }
    var selectedTab by rememberSaveable { mutableStateOf(0) }

    SectionTitle(title = stringResource(R.string.reader_debug_title))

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
                    text = stringResource(R.string.reader_debug_section_hint),
                    fontSize = 13.sp,
                    color = GashTextSecondary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(
                        if (expanded) R.string.reader_debug_collapse
                        else R.string.reader_debug_expand
                    ),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = GashGreen
                )
            }

            if (expanded) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Text(
                        text = stringResource(R.string.reader_debug_intro_hint),
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                        color = GashTextSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = GashGreen,
                        divider = {}
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text(stringResource(R.string.reader_debug_tab_scale)) },
                            selectedContentColor = GashGreen,
                            unselectedContentColor = GashTextSecondary
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text(stringResource(R.string.reader_debug_tab_rfid)) },
                            selectedContentColor = GashGreen,
                            unselectedContentColor = GashTextSecondary
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    when (selectedTab) {
                        0 -> ReaderPanel(
                            state = state.scaleState,
                            logs = state.scaleLogs,
                            receivedCount = state.scaleReceivedCount,
                            fileSizeBytes = state.scaleFileSizeBytes,
                            address = state.scaleAddress,
                            onConnect = viewModel::connectScale,
                            onDisconnect = viewModel::disconnectScale,
                            onClear = viewModel::clearScaleLogs,
                            onShare = viewModel::scaleLogPath,
                            emptyMessage = stringResource(R.string.reader_debug_no_data_scale),
                            shareTitle = stringResource(R.string.reader_debug_share_scale),
                            emptyToast = stringResource(R.string.reader_debug_empty_share)
                        )
                        1 -> ReaderPanel(
                            state = state.rfidState,
                            logs = state.rfidLogs,
                            receivedCount = state.rfidReceivedCount,
                            fileSizeBytes = state.rfidFileSizeBytes,
                            address = state.rfidAddress,
                            onConnect = viewModel::connectRfid,
                            onDisconnect = viewModel::disconnectRfid,
                            onClear = viewModel::clearRfidLogs,
                            onShare = viewModel::rfidLogPath,
                            emptyMessage = stringResource(R.string.reader_debug_no_data_rfid),
                            rfidDisabled = !state.settings.rfidEnabled,
                            rfidDisabledHint = stringResource(R.string.reader_debug_rfid_disabled_hint),
                            shareTitle = stringResource(R.string.reader_debug_share_rfid),
                            emptyToast = stringResource(R.string.reader_debug_empty_share)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderPanel(
    state: RfidConnectionState,
    logs: List<ReaderDebugLogEntry>,
    receivedCount: Int,
    fileSizeBytes: Long,
    address: String,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onClear: () -> Unit,
    onShare: () -> String?,
    emptyMessage: String,
    shareTitle: String,
    emptyToast: String,
    rfidDisabled: Boolean = false,
    rfidDisabledHint: String = ""
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusBadge(state = state)
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.reader_debug_address_label, address),
                fontSize = 12.sp,
                color = GashTextSecondary,
                modifier = Modifier.weight(1f)
            )
        }
        if (state is RfidConnectionState.Error) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = state.message,
                fontSize = 11.sp,
                color = GashError_RED
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.reader_debug_chunks_count, receivedCount),
                fontSize = 12.sp,
                color = GashTextSecondary
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "·  " + stringResource(R.string.reader_debug_size_label, formatFileSize(fileSizeBytes)),
                fontSize = 12.sp,
                color = GashTextSecondary
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val connected = state is RfidConnectionState.Connected ||
                    state is RfidConnectionState.Connecting
            if (connected) {
                OutlinedButton(
                    onClick = onDisconnect,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.reader_debug_disconnect),
                        color = GashError_RED
                    )
                }
            } else {
                Button(
                    onClick = onConnect,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    enabled = !rfidDisabled,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GashGreen,
                        contentColor = Color.White
                    )
                ) {
                    Text(stringResource(R.string.reader_debug_connect))
                }
            }
            OutlinedButton(
                onClick = onClear,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                enabled = logs.isNotEmpty()
            ) {
                Text(
                    text = stringResource(R.string.reader_debug_clear),
                    color = GashTextSecondary
                )
            }
            OutlinedButton(
                onClick = {
                    scope.launch {
                        val path = withContext(Dispatchers.IO) { onShare() }
                        val file = path?.let { File(it) }
                        if (file == null || !file.exists() || file.length() == 0L) {
                            Toast.makeText(context, emptyToast, Toast.LENGTH_SHORT).show()
                        } else {
                            shareFile(context, file.absolutePath, "text/plain", shareTitle)
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.reader_debug_share),
                    color = GashGreen
                )
            }
        }

        if (rfidDisabled) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = rfidDisabledHint,
                fontSize = 12.sp,
                color = GashOrange
            )
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = GashBorder)
        Spacer(Modifier.height(8.dp))
        LogConsole(logs = logs, emptyMessage = emptyMessage)
    }
}

@Composable
private fun StatusBadge(state: RfidConnectionState) {
    val connectedLabel = stringResource(R.string.reader_debug_state_connected)
    val connectingLabel = stringResource(R.string.reader_debug_state_connecting)
    val disconnectedLabel = stringResource(R.string.reader_debug_state_disconnected)
    val errorLabel = stringResource(R.string.reader_debug_state_error)

    val (label, color) = when (state) {
        is RfidConnectionState.Connected -> connectedLabel to GashGreen
        is RfidConnectionState.Connecting -> connectingLabel to GashOrange
        is RfidConnectionState.Disconnected -> disconnectedLabel to GashTextSecondary
        is RfidConnectionState.Error -> errorLabel to GashError_RED
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun LogConsole(
    logs: List<ReaderDebugLogEntry>,
    emptyMessage: String
) {
    val listState = rememberLazyListState()
    val formatter = remember { SimpleDateFormat("HH:mm:ss.SSS", Locale.US) }

    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            listState.animateScrollToItem(logs.lastIndex)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 140.dp, max = 260.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(GashBackground_GRAY)
    ) {
        if (logs.isEmpty()) {
            Text(
                text = emptyMessage,
                fontSize = 12.sp,
                color = GashTextSecondary,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 12.dp,
                    vertical = 10.dp
                ),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(
                    items = logs,
                    key = { index, _ -> index }
                ) { index, entry ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = formatter.format(Date(entry.timestampMs)),
                            fontSize = 10.sp,
                            color = GashTextSecondary,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = entry.text,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (index < logs.lastIndex) {
                            Spacer(Modifier.height(4.dp))
                            HorizontalDivider(color = GashBorder.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}


private fun formatFileSize(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    return String.format(Locale.US, "%.1f MB", mb)
}
