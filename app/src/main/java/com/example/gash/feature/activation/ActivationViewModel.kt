package com.example.gash.feature.activation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gash.R
import com.example.gash.domain.error.DomainError
import com.example.gash.domain.model.ActivationRequest
import com.example.gash.domain.usecase.activation.ActivateDeviceUseCase
import com.example.gash.domain.usecase.activation.PrepareActivationRequestUseCase
import com.example.gash.domain.usecase.activation.SendActivationRequestUseCase
import com.example.gash.ui.helper.UiText
import com.example.gash.ui.helper.toUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class ActivationViewModel @Inject constructor(
    private val activateDeviceUseCase: ActivateDeviceUseCase,
    private val prepareActivationRequestUseCase: PrepareActivationRequestUseCase,
    private val sendActivationRequestUseCase: SendActivationRequestUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActivationUiState())
    val uiState: StateFlow<ActivationUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ActivationEvent>()
    val events: SharedFlow<ActivationEvent> = _events.asSharedFlow()

    private var countdownJob: Job? = null
    private var lastRequest: ActivationRequest? = null

    fun onFarmNameChange(value: String) =
        _uiState.update { it.copy(farmName = value, formError = null, manualMessage = null) }

    fun onPhoneNumberChange(value: String) =
        _uiState.update { it.copy(phoneNumber = value, formError = null, manualMessage = null) }

    fun onRequestCode() {
        val s = _uiState.value
        if (s.farmName.isBlank() || s.phoneNumber.isBlank()) {
            _uiState.update { it.copy(formError = UiText.StringResource(R.string.activation_form_fillAllFields)) }
            return
        }
        sendRequest()
    }

    fun onSmsPermissionResult(granted: Boolean) {
        if (!granted) {
            _uiState.update {
                it.copy(
                    formError = DomainError.SmsPermissionDenied.toUiText(),
                    manualMessage = lastRequest?.messageText
                )
            }
            return
        }
        if (_uiState.value.step == ActivationStep.CodeEntry) onResendCode() else onRequestCode()
    }

    fun onManualSendConfirmed() {
        val request = lastRequest ?: return
        showCodeEntry(request.phoneNumber)
    }

    fun onEditClick() {
        countdownJob?.cancel()
        _uiState.update { it.copy(step = ActivationStep.Form, formError = null, manualMessage = null) }
    }

    fun onCodeChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(CODE_LENGTH)
        _uiState.update { it.copy(enteredCode = digits, isCodeError = false) }
    }

    fun onResendCode() {
        _uiState.update { it.copy(isCodeError = false, enteredCode = "") }
        sendRequest()
    }

    private fun sendRequest() {
        val s = _uiState.value
        if (s.isRequestingCode) return

        viewModelScope.launch {
            _uiState.update { it.copy(isRequestingCode = true, formError = null, manualMessage = null) }

            val prepared = prepareActivationRequestUseCase(s.farmName, s.phoneNumber)
            val request = prepared.getOrNull()
            if (request == null) {
                _uiState.update {
                    it.copy(isRequestingCode = false, formError = prepared.exceptionOrNull()?.toUiText())
                }
                return@launch
            }
            lastRequest = request

            val sent = sendActivationRequestUseCase(request)
            _uiState.update { it.copy(isRequestingCode = false) }

            if (sent.isSuccess) {
                showCodeEntry(request.phoneNumber)
                return@launch
            }

            val error = sent.exceptionOrNull()
            if (error is DomainError.SmsPermissionDenied) {
                _events.emit(ActivationEvent.RequestSmsPermission)
            } else {
                _uiState.update {
                    it.copy(formError = error?.toUiText(), manualMessage = request.messageText)
                }
            }
        }
    }

    private fun showCodeEntry(phoneNumber: String) {
        _uiState.update {
            it.copy(
                phoneNumber = phoneNumber,
                step = ActivationStep.CodeEntry,
                isCodeError = false,
                enteredCode = "",
                formError = null,
                manualMessage = null
            )
        }
        startCountdown()
    }

    fun onSubmitCode() {
        val s = _uiState.value
        if (s.enteredCode.length != CODE_LENGTH || s.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = activateDeviceUseCase(
                farmName = s.farmName,
                phoneNumber = s.phoneNumber,
                enteredCode = s.enteredCode
            )
            _uiState.update { it.copy(isSubmitting = false) }
            if (result.isSuccess) {
                _events.emit(ActivationEvent.NavigateToHome)
            } else {
                val error = result.exceptionOrNull()
                if (error is DomainError.InvalidActivationCode) {
                    _uiState.update { it.copy(isCodeError = true) }
                } else {
                    countdownJob?.cancel()
                    _uiState.update {
                        it.copy(formError = error?.toUiText(), enteredCode = "", remainingSeconds = 0)
                    }
                }
            }
        }
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (remaining in COUNTDOWN_SECONDS downTo 0) {
                _uiState.update { it.copy(remainingSeconds = remaining) }
                delay(1000.milliseconds)
            }
        }
    }

    companion object {
        const val CODE_LENGTH = 4
        private const val COUNTDOWN_SECONDS = 59
    }

    fun onCodeFocus() {
        _uiState.update { it.copy(isCodeError = false) }
    }
}