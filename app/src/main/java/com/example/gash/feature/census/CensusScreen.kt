package com.example.gash.feature.census

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import com.example.gash.R
import com.example.gash.ui.theme.GashBackground_WHITE
import com.example.gash.ui.theme.GashGreen

data class CensusActions(
    val onBack: () -> Unit,
    val onHerdSelected: (Long) -> Unit,
    val onModeSelected: (com.example.gash.domain.model.CensusMode) -> Unit,
    val onStartClick: () -> Unit,
    val onStopClick: () -> Unit,
    val onConfirmStop: () -> Unit,
    val onDismissStop: () -> Unit,
    val onRetryFetch: () -> Unit,
    val onCancelClick: () -> Unit,
    val onConfirmCancel: () -> Unit,
    val onDismissCancel: () -> Unit,
    val onShowClick: () -> Unit,
    val onStatClick: (CensusListFilter) -> Unit,
    val onFilterSelected: (CensusListFilter) -> Unit,
    val onDismissList: () -> Unit,
    val onConnectionClick: () -> Unit,
    val onDone: () -> Unit
)

@Composable
fun CensusScreen(uiState: CensusUiState, actions: CensusActions) {
    // سرشماری طولانی است و گوشی نباید وسط آن قفل شود و هات‌اسپات/اتصال قطع شود.
    val keepScreenOn = uiState.phase in setOf(
        CensusPhase.STARTING, CensusPhase.COUNTING, CensusPhase.FETCHING
    )
    val view = LocalView.current
    DisposableEffect(keepScreenOn) {
        view.keepScreenOn = keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    // بازگشت سیستمی همان منطق دکمه‌ی بازگشت هدر را دارد (در حین دریافت اطلاعات مسدود است).
    BackHandler(onBack = actions.onBack)

    Box(modifier = Modifier.fillMaxSize().background(GashBackground_WHITE)) {
        when (uiState.phase) {
            CensusPhase.LOADING -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = GashGreen
            )

            CensusPhase.SELECT_HERD -> CensusHerdSelect(
                herds = uiState.herds,
                onBack = actions.onBack,
                onHerdSelected = actions.onHerdSelected
            )

            CensusPhase.SELECT_MODE -> CensusModeSelect(
                herdName = uiState.herdName,
                connection = uiState.connection,
                isBusy = uiState.isBusy,
                onBack = actions.onBack,
                onConnectionClick = actions.onConnectionClick,
                onModeSelected = actions.onModeSelected
            )

            CensusPhase.READY, CensusPhase.STARTING, CensusPhase.COUNTING ->
                CensusSessionPanel(state = uiState, actions = actions)

            CensusPhase.FETCHING -> CensusFetchPanel(state = uiState)

            CensusPhase.FETCH_FAILED -> CensusFailedPanel(state = uiState, actions = actions)

            CensusPhase.RESULT -> CensusResultPanel(state = uiState, actions = actions)
        }
    }

    uiState.listFilter?.let { filter ->
        CensusListSheet(
            uiState = uiState,
            filter = filter,
            onFilterSelected = actions.onFilterSelected,
            onDismiss = actions.onDismissList
        )
    }

    if (uiState.isStopConfirmOpen) {
        AlertDialog(
            onDismissRequest = actions.onDismissStop,
            title = { Text(stringResource(R.string.census_stop_title)) },
            text = { Text(stringResource(R.string.census_stop_message)) },
            confirmButton = {
                TextButton(onClick = actions.onConfirmStop) {
                    Text(stringResource(R.string.census_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = actions.onDismissStop) {
                    Text(stringResource(R.string.census_dialog_back))
                }
            }
        )
    }

    if (uiState.isCancelConfirmOpen) {
        AlertDialog(
            onDismissRequest = actions.onDismissCancel,
            title = { Text(stringResource(R.string.census_cancel_title)) },
            text = { Text(stringResource(R.string.census_cancel_message)) },
            confirmButton = {
                TextButton(onClick = actions.onConfirmCancel) {
                    Text(stringResource(R.string.census_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = actions.onDismissCancel) {
                    Text(stringResource(R.string.census_dialog_back))
                }
            }
        )
    }
}
