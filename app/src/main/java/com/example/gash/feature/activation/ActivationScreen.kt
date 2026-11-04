package com.example.gash.feature.activation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gash.core.feedback.FeedbackType
import com.example.gash.core.feedback.LocalFeedback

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
    val player = LocalFeedback.current

    LaunchedEffect(uiState.isCodeError) {
        if (uiState.isCodeError) player?.play(FeedbackType.Error)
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