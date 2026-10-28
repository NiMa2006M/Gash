package com.example.gash.feature.activation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ActivationRoute(
    onActivated: () -> Unit,
    viewModel: ActivationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> viewModel.onSmsPermissionResult(granted) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                ActivationEvent.NavigateToHome -> onActivated()
                ActivationEvent.RequestSmsPermission ->
                    smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
            }
        }
    }

    when (uiState.step) {

        ActivationStep.Form -> {
            ActivationFormContent(
                uiState = uiState,
                onFarmNameChange = viewModel::onFarmNameChange,
                onPhoneNumberChange = viewModel::onPhoneNumberChange,
                onRequestCode = viewModel::onRequestCode,
                onManualSendConfirmed = viewModel::onManualSendConfirmed
            )
        }

        ActivationStep.CodeEntry -> {
            ActivationCodeContent(
                uiState = uiState,
                onCodeChange = viewModel::onCodeChange,
                onSubmitCode = viewModel::onSubmitCode,
                onResendCode = viewModel::onResendCode,
                onEditClick = viewModel::onEditClick,
                onCodeFocus = viewModel::onCodeFocus,
            )
        }
    }
}