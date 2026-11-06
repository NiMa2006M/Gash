package com.example.gash.feature.census

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gash.core.feedback.FeedbackType
import com.example.gash.core.feedback.LocalFeedback

@Composable
fun CensusRoute(
    onBack: () -> Unit,
    viewModel: CensusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val player = LocalFeedback.current
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CensusEvent.ResultReady -> player?.play(
                    if (event.hasDiscrepancy) FeedbackType.Warning else FeedbackType.Complete
                )

                is CensusEvent.Message ->
                    Toast.makeText(context, event.text.asString(context), Toast.LENGTH_SHORT).show()
            }
        }
    }

    val actions = remember(viewModel, onBack) {
        CensusActions(
            onBack = { if (!viewModel.onBackPressed()) onBack() },
            onHerdSelected = viewModel::onHerdSelected,
            onModeSelected = viewModel::onModeSelected,
            onStartClick = viewModel::onStartClick,
            onStopClick = viewModel::onStopClick,
            onConfirmStop = viewModel::onConfirmStop,
            onDismissStop = viewModel::onDismissStop,
            onRetryFetch = viewModel::onRetryFetch,
            onCancelClick = viewModel::onCancelClick,
            onConfirmCancel = viewModel::onConfirmCancel,
            onDismissCancel = viewModel::onDismissCancel,
            onShowClick = viewModel::onShowClick,
            onStatClick = viewModel::onOpenList,
            onFilterSelected = viewModel::onFilterSelected,
            onDismissList = viewModel::onDismissList,
            onConnectionClick = viewModel::onConnectionClick,
            onDone = onBack
        )
    }

    CensusScreen(uiState = uiState, actions = actions)
}
