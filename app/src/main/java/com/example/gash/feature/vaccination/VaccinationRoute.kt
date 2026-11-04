package com.example.gash.feature.vaccination

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gash.core.feedback.FeedbackType
import com.example.gash.core.feedback.LocalFeedback

@Composable
fun VaccinationRoute(
    onBack: () -> Unit,
    onAnimalClick: (Long) -> Unit,
    onNavigateToVaccineSettings: () -> Unit,
    viewModel: VaccinationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val player = LocalFeedback.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is VaccinationEvent.Finished) {
                player?.play(FeedbackType.Complete)
                onBack()
            }
        }
    }

    val actions = remember(viewModel, onBack, onAnimalClick, onNavigateToVaccineSettings) {
        VaccinationActions(
            onBack = onBack,
            onTabSelected = viewModel::onTabSelected,
            onOpenPicker = viewModel::onOpenPicker,
            onDismissPicker = viewModel::onDismissPicker,
            onVaccineTypeSelected = viewModel::onVaccineTypeSelected,
            onHerdSelected = viewModel::onHerdSelected,
            onInjectionSiteSelected = viewModel::onInjectionSiteSelected,
            onDoseChange = viewModel::onDoseChange,
            onOperatorNameChange = viewModel::onOperatorNameChange,
            onContinueClick = viewModel::onContinueClick,
            onGoToVaccineSettings = onNavigateToVaccineSettings,
            onRfidChange = viewModel::onRfidChange,
            onRegisterClick = viewModel::onRegisterClick,
            onConfirmHerdMismatch = viewModel::onConfirmHerdMismatch,
            onDismissHerdMismatch = viewModel::onDismissHerdMismatch,
            onRecordClick = { record -> onAnimalClick(record.animalId) },
            onRecordDeleteClick = viewModel::onRecordDeleteClick,
            onConfirmDeleteRecord = {
                player?.play(FeedbackType.Warning)
                viewModel.onConfirmDeleteRecord()
            },
            onDismissDeleteRecord = viewModel::onDismissDeleteRecord,
            onFinishClick = viewModel::onFinishClick,
            onConfirmFinish = viewModel::onConfirmFinish,
            onDismissFinish = viewModel::onDismissFinish
        )
    }

    VaccinationScreen(uiState = uiState, actions = actions)
}