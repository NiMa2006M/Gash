package com.example.gash.feature.filetransfer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gash.R
import com.example.gash.core.common.formatDate
import com.example.gash.ui.theme.GashGreen
import com.example.gash.ui.theme.GashTextSecondary

@Composable
fun FileTransferScreen(
    uiState: FileTransferUiState,
    onRetryConnectivity: () -> Unit,
    onOptionSelected: (ExportOption) -> Unit,
    onOperationSelected: (Long) -> Unit,
    onSessionSelected: (Long) -> Unit,
    onCensusSelected: (Long) -> Unit,
    onExportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        FileTransferHeader(
            title = stringResource(R.string.file_transfer_title),
            subtitle = stringResource(R.string.file_transfer_subtitle)
        )

        when (uiState.connectivity) {
            ConnectivityStatus.CHECKING -> Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = GashGreen)
            }

            ConnectivityStatus.OFFLINE -> NoInternetContent(
                onRetry = onRetryConnectivity,
                modifier = Modifier.weight(1f)
            )

            ConnectivityStatus.ONLINE -> ExportContent(
                uiState = uiState,
                onOptionSelected = onOptionSelected,
                onOperationSelected = onOperationSelected,
                onSessionSelected = onSessionSelected,
                onCensusSelected = onCensusSelected,
                onExportClick = onExportClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ExportContent(
    uiState: FileTransferUiState,
    onOptionSelected: (ExportOption) -> Unit,
    onOperationSelected: (Long) -> Unit,
    onSessionSelected: (Long) -> Unit,
    onCensusSelected: (Long) -> Unit,
    onExportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = LocalConfiguration.current.locales[0]

    Column(modifier = modifier.fillMaxWidth()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "title") {
                Text(
                    text = stringResource(R.string.file_transfer_choose_data),
                    color = GashTextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            ExportOption.entries.forEach { option ->
                item(key = option.name) {
                    ExportOptionCard(
                        option = option,
                        selected = option == uiState.selectedOption,
                        onClick = { onOptionSelected(option) }
                    )
                }

                if (option == ExportOption.VACCINATION && uiState.selectedOption == option) {
                    item(key = "vaccination_picker") {
                        OperationPicker(
                            items = uiState.operations,
                            selectedId = uiState.selectedOperationId,
                            idOf = { it.id },
                            startedAtOf = { it.startedAt },
                            searchTextOf = { op, loc ->
                                listOfNotNull(
                                    op.id.toString(),
                                    op.vaccineTypeName,
                                    op.herdName,
                                    op.operatorName,
                                    formatDate(op.startedAt, loc)
                                ).joinToString(" ")
                            },
                            sheetTitle = stringResource(R.string.file_transfer_choose_operation),
                            placeholder = stringResource(R.string.file_transfer_picker_choose_operation),
                            emptyText = stringResource(R.string.file_transfer_operations_empty),
                            onSelect = onOperationSelected,
                            modifier = Modifier.padding(start = 12.dp)
                        ) { op, selected, showRadio, onClick ->
                            VaccinationOperationItem(
                                summary = op,
                                selected = selected,
                                locale = locale,
                                onClick = onClick,
                                showRadio = showRadio
                            )
                        }
                    }
                }

                if (option == ExportOption.WEIGHING_SESSION && uiState.selectedOption == option) {
                    item(key = "weighing_picker") {
                        OperationPicker(
                            items = uiState.weighingSessions,
                            selectedId = uiState.selectedSessionId,
                            idOf = { it.id },
                            startedAtOf = { it.startedAt },
                            searchTextOf = { session, loc ->
                                listOf(
                                    session.id.toString(),
                                    session.herdName,
                                    formatDate(session.startedAt, loc)
                                ).joinToString(" ")
                            },
                            sheetTitle = stringResource(R.string.file_transfer_choose_session),
                            placeholder = stringResource(R.string.file_transfer_picker_choose_session),
                            emptyText = stringResource(R.string.file_transfer_sessions_empty),
                            onSelect = onSessionSelected,
                            modifier = Modifier.padding(start = 12.dp)
                        ) { session, selected, showRadio, onClick ->
                            WeighingSessionItem(
                                summary = session,
                                selected = selected,
                                locale = locale,
                                onClick = onClick,
                                showRadio = showRadio
                            )
                        }
                    }
                }

                if (option == ExportOption.CENSUS && uiState.selectedOption == option) {
                    item(key = "census_picker") {
                        OperationPicker(
                            items = uiState.censusOperations,
                            selectedId = uiState.selectedCensusId,
                            idOf = { it.id },
                            startedAtOf = { it.startedAt },
                            searchTextOf = { census, loc ->
                                listOf(
                                    census.id.toString(),
                                    census.herdName,
                                    formatDate(census.startedAt, loc)
                                ).joinToString(" ")
                            },
                            sheetTitle = stringResource(R.string.file_transfer_choose_census),
                            placeholder = stringResource(R.string.file_transfer_picker_choose_census),
                            emptyText = stringResource(R.string.file_transfer_census_empty),
                            onSelect = onCensusSelected,
                            modifier = Modifier.padding(start = 12.dp)
                        ) { census, selected, showRadio, onClick ->
                            CensusOperationItem(
                                summary = census,
                                selected = selected,
                                locale = locale,
                                onClick = onClick,
                                showRadio = showRadio
                            )
                        }
                    }
                }
            }
        }

        ExportActionBar(
            canExport = uiState.canExport,
            isExporting = uiState.isExporting,
            error = uiState.error,
            onClick = onExportClick
        )
    }
}