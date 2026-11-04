package com.example.gash.feature.animal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gash.core.feedback.FeedbackType
import com.example.gash.core.feedback.LocalFeedback

@Composable
fun AnimalDetailRoute(
    onBack: () -> Unit,
    viewModel: AnimalDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val player = LocalFeedback.current
    AnimalDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onRecordWeightClick = viewModel::onRecordWeightClick,
        onDismissRecordWeight = viewModel::onDismissRecordWeight,
        onConfirmRecordWeight = { kg -> player?.play(FeedbackType.Success); viewModel.onConfirmRecordWeight(kg) },
        onEditTagsClick = viewModel::onEditTagsClick,
        onDismissEditTags = viewModel::onDismissEditTags,
        onConfirmEditTags = { t -> player?.play(FeedbackType.Success); viewModel.onConfirmEditTags(t) },
        onMoveHerdClick = viewModel::onMoveHerdClick,
        onDismissMoveHerd = viewModel::onDismissMoveHerd,
        onHerdSelected = { id -> player?.play(FeedbackType.Success); viewModel.onHerdSelected(id) },
        onExpireClick = viewModel::onExpireClick,
        onDismissExpireConfirm = viewModel::onDismissExpireConfirm,
        onConfirmExpire = { player?.play(FeedbackType.Warning); viewModel.onConfirmExpire() },
        onRestoreClick = { player?.play(FeedbackType.Success); viewModel.onRestoreClick() }
    )
}