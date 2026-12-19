package com.example.gash.feature.treatment

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gash.core.feedback.FeedbackType
import com.example.gash.core.feedback.LocalFeedback

@Composable
fun TreatmentFormRoute(
    onBack: () -> Unit,
    viewModel: TreatmentFormViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val player = LocalFeedback.current

    LaunchedEffect(uiState.savedAnimalCount) {
        if (uiState.savedAnimalCount != null) player?.play(FeedbackType.Complete)
    }

    val actions = remember(viewModel, onBack) {
        TreatmentFormActions(
            onBack = onBack,
            onPlaqueChange = viewModel::onPlaqueChange,
            onFindAnimal = viewModel::onFindAnimal,
            onOpenPicker = viewModel::onOpenPicker,
            onDismissPicker = viewModel::onDismissPicker,
            onHerdSelected = viewModel::onHerdSelected,
            onDiseaseSelected = viewModel::onDiseaseSelected,
            onDiseaseQueryChange = viewModel::onDiseaseQueryChange,
            onAddDisease = viewModel::onAddDisease,
            onArchiveDiseaseClick = viewModel::onArchiveDiseaseClick,
            onDismissArchiveDisease = viewModel::onDismissArchiveDisease,
            onConfirmArchiveDisease = {
                player?.play(FeedbackType.Warning)
                viewModel.onConfirmArchiveDisease()
            },
            onTreatmentSelected = viewModel::onTreatmentSelected,
            onTreatmentQueryChange = viewModel::onTreatmentQueryChange,
            onAddTreatment = viewModel::onAddTreatment,
            onDosageChange = viewModel::onDosageChange,
            onDurationChange = viewModel::onDurationChange,
            onNotesChange = viewModel::onNotesChange,
            onSaveAsDefaultsChange = viewModel::onSaveAsDefaultsChange,
            onArchiveTreatmentClick = viewModel::onArchiveTreatmentClick,
            onDismissArchiveTreatment = viewModel::onDismissArchiveTreatment,
            onConfirmArchiveTreatment = {
                player?.play(FeedbackType.Warning)
                viewModel.onConfirmArchiveTreatment()
            },
            onSave = viewModel::onSave,
            onRecordAnother = viewModel::onRecordAnother
        )
    }

    TreatmentFormScreen(uiState = uiState, actions = actions)
}