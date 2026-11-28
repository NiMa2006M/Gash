package com.example.gash.feature.weight

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gash.core.feedback.FeedbackType
import com.example.gash.core.feedback.LocalFeedback
import com.example.gash.feature.weight.WeighingImportSheet
import com.example.gash.ui.theme.GashGreen

@Composable
fun WeightScreen(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    onSessionActiveChange: (Boolean) -> Unit = {},
    viewModel: WeighingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val player = LocalFeedback.current
    val context = LocalContext.current
    val view = LocalView.current
    var isImportSheetOpen by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(isActive) {
        viewModel.setActive(isActive)
        onDispose { viewModel.setActive(false) }
    }

    LaunchedEffect(state.phase) {
        if (state.phase != WeighingPhase.LOADING) {
            onSessionActiveChange(state.phase == WeighingPhase.WEIGHING)
        }
    }

    val keepScreenOn = isActive && state.phase == WeighingPhase.WEIGHING
    DisposableEffect(keepScreenOn) {
        view.keepScreenOn = keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is WeighingEvent.Identified -> player?.play(FeedbackType.Tick)
                is WeighingEvent.Recorded -> player?.play(
                    if (event.warning) FeedbackType.Warning else FeedbackType.Success
                )
                is WeighingEvent.SessionFinished -> player?.play(FeedbackType.Complete)
                is WeighingEvent.Message ->
                    Toast.makeText(context, event.text.asString(context), Toast.LENGTH_SHORT).show()
            }
        }
    }

    val actions = remember(viewModel) {
        WeighingActions(
            onHerdSelected = viewModel::onHerdSelected,
            onSettingsClick = { viewModel.onSettingsSheet(true) },
            onManualClick = viewModel::onManualClick,
            onFinishClick = viewModel::onFinishClick,
            onShowAllRecords = { viewModel.onRecordsSheet(true) },
            onRemeasure = viewModel::onRemeasureClick,
            onCancelRemeasure = viewModel::onCancelRemeasure
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (state.phase) {
            WeighingPhase.LOADING -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = GashGreen
            )

            WeighingPhase.SELECT_HERD -> WeighingHerdPicker(
                herds = state.herds,
                enabled = !state.isBusy,
                onHerdSelected = actions.onHerdSelected,
                onSettingsClick = actions.onSettingsClick
            )

            WeighingPhase.WEIGHING -> WeighingSessionContent(state = state, actions = actions)
        }
    }

    if (isImportSheetOpen) {
        WeighingImportSheet(onDismiss = { isImportSheetOpen = false })
    }

    state.manualEntry?.let { entry ->
        WeighingManualEntrySheet(
            entry = entry,
            sessionHerdId = state.session?.herdId,
            onQueryChange = viewModel::onManualQueryChange,
            onSelect = viewModel::onManualSelect,
            onRegisterNew = viewModel::onManualRegisterNew,
            onDismiss = viewModel::onManualDismiss
        )
    }

    state.unknownPrompt?.let { prompt ->
        WeighingUnknownTagDialog(
            prompt = prompt,
            herdName = state.herdName,
            onConfirm = viewModel::onUnknownConfirm,
            onDismiss = viewModel::onUnknownDismiss
        )
    }

    state.duplicatePrompt?.let { prompt ->
        WeighingDuplicateDialog(prompt = prompt, onChoice = viewModel::onDuplicateChoice)
    }

    if (state.isFinishConfirmOpen) {
        WeighingFinishDialog(
            state = state,
            onConfirm = viewModel::onConfirmFinish,
            onDismiss = viewModel::onDismissFinish
        )
    }

    if (state.isRecordsSheetOpen) {
        WeighingRecordsSheet(state = state, onDismiss = { viewModel.onRecordsSheet(false) })
    }

    if (state.isSettingsSheetOpen) {
        WeighingSettingsSheet(
            onCalibrate = viewModel::onCalibrateClick,
            isCalibrating = state.isCalibrating,
            onDismiss = { viewModel.onSettingsSheet(false) },
            onImportClick = {
                viewModel.onSettingsSheet(false)
                isImportSheetOpen = true
            }
        )
    }
}
