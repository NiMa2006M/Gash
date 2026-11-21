package com.example.gash.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeRoute(
    onNavigateToHerdDetail: (Long) -> Unit,
    onOperationClick: (HomeOperation) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    onProfileClick: () -> Unit,
    onWeighingLockChange: (Boolean) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onNavigateToHerdDetail = onNavigateToHerdDetail,
        onOperationClick = onOperationClick,
        onProfileClick = onProfileClick,
        onWeighingLockChange = onWeighingLockChange
    )
}