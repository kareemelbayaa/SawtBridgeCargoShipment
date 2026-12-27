package com.tajalhowah.myapplication.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.PasswordValidator
import com.tajalhowah.myapplication.domain.model.PhoneValidator
import com.tajalhowah.myapplication.domain.model.UserRole
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.usecase.LoginWithPhoneUseCase
import com.tajalhowah.myapplication.domain.usecase.LogoutUseCase
import com.tajalhowah.myapplication.domain.usecase.ObserveSessionUseCase
import com.tajalhowah.myapplication.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AuthDestination {
    data object Login : AuthDestination
    data object CustomerHome : AuthDestination
    data object DriverHome : AuthDestination
}

data class AuthUiState(
    val isLoadingSession: Boolean = true,
    val session: AuthSession? = null,
    val destination: AuthDestination = AuthDestination.Login,
    val sessionError: Throwable? = null,
)

data class LoginFormState(
    val phone: String = "",
    val password: String = "",
    val isSubmitting: Boolean = false,
    val phoneError: Int? = null,
    val passwordError: Int? = null,
    val formError: Int? = null,
    val formErrorCause: Throwable? = null,
)

data class RegisterFormState(
    val name: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isDriver: Boolean = false,
    val vehicleType: VehicleType? = null,
    val vehiclePlate: String = "",
    val isSubmitting: Boolean = false,
    val nameError: Int? = null,
    val phoneError: Int? = null,
    val passwordError: Int? = null,
    val confirmError: Int? = null,
    val formError: Int? = null,
    val formErrorCause: Throwable? = null,
)

sealed interface AuthEvent {
    data object LoggedOut : AuthEvent
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val observeSession: ObserveSessionUseCase,
    private val logout: LogoutUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private val _events = Channel<AuthEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var sessionJob: Job? = null

    init {
        startObservingSession()
    }

    fun retrySession() = startObservingSession()

    private fun startObservingSession() {
        sessionJob?.cancel()
        _state.update { it.copy(isLoadingSession = true, sessionError = null) }
        sessionJob = viewModelScope.launch {
            observeSession()
                .catch { e ->
                    if (e is CancellationException) throw e
                    _state.update {
                        it.copy(
                            isLoadingSession = false,
                            session = null,
                            destination = AuthDestination.Login,
                            sessionError = e,
                        )
                    }
                }
                .collect { session ->
                    val destination = when {
                        session == null -> AuthDestination.Login
                        session.role == UserRole.DRIVER -> AuthDestination.DriverHome
                        else -> AuthDestination.CustomerHome
                    }
                    _state.update {
                        it.copy(
                            isLoadingSession = false,
                            session = session,
                            destination = destination,
                            sessionError = null,
                        )
                    }
                }
        }
    }

    fun logoutNow() {
        viewModelScope.launch {
            logout()
            _events.send(AuthEvent.LoggedOut)
        }
    }
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginWithPhone: LoginWithPhoneUseCase,
) : ViewModel() {
    private val _form = MutableStateFlow(LoginFormState())
    val form: StateFlow<LoginFormState> = _form.asStateFlow()

    fun onPhoneChange(value: String) = _form.update { it.copy(phone = value, phoneError = null, formError = null, formErrorCause = null) }
    fun onPasswordChange(value: String) = _form.update { it.copy(password = value, passwordError = null, formError = null, formErrorCause = null) }

    fun submit(onSuccess: () -> Unit = {}) {
        val current = _form.value
        if (current.isSubmitting) return
        val phoneError = phoneErrorResource(current.phone)
        val passwordError = passwordErrorResource(current.password)
        if (phoneError != null || passwordError != null) {
            _form.update { it.copy(phoneError = phoneError, passwordError = passwordError) }
            return
        }
        _form.update { it.copy(isSubmitting = true, formError = null, formErrorCause = null) }
        viewModelScope.launch {
            loginWithPhone(current.phone, current.password)
                .onSuccess {
                    _form.update { it.copy(isSubmitting = false, formErrorCause = null) }
                    onSuccess()
                }
                .onFailure { e ->
                    if (e is CancellationException) throw e
                    _form.update {
                        it.copy(
                            isSubmitting = false,
                            formError = R.string.error_login_failed,
                            formErrorCause = e,
                        )
                    }
                }
        }
    }
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val register: RegisterUseCase,
) : ViewModel() {
    private val _form = MutableStateFlow(RegisterFormState())
    val form: StateFlow<RegisterFormState> = _form.asStateFlow()

    fun onNameChange(v: String) = _form.update { it.copy(name = v, nameError = null, formError = null, formErrorCause = null) }
    fun onPhoneChange(v: String) = _form.update { it.copy(phone = v, phoneError = null, formError = null, formErrorCause = null) }
    fun onPasswordChange(v: String) = _form.update { it.copy(password = v, passwordError = null, confirmError = null, formError = null, formErrorCause = null) }
    fun onConfirmChange(v: String) = _form.update { it.copy(confirmPassword = v, confirmError = null, formError = null, formErrorCause = null) }
    fun onIsDriverChange(v: Boolean) = _form.update {
        it.copy(
            isDriver = v,
            vehicleType = if (v) it.vehicleType else null,
            vehiclePlate = if (v) it.vehiclePlate else "",
            formError = null,
            formErrorCause = null,
        )
    }
    fun onVehicleTypeChange(v: VehicleType?) = _form.update { it.copy(vehicleType = v, formError = null, formErrorCause = null) }
    fun onVehiclePlateChange(v: String) = _form.update { it.copy(vehiclePlate = v, formError = null, formErrorCause = null) }

    fun submit(onSuccess: () -> Unit = {}) {
        val current = _form.value
        if (current.isSubmitting) return
        val nameError = if (current.name.isBlank()) R.string.error_name_required else null
        val phoneError = phoneErrorResource(current.phone)
        val passwordError = passwordErrorResource(current.password)
        val confirmError = when {
            current.confirmPassword.isEmpty() -> R.string.error_confirm_password_required
            current.confirmPassword != current.password -> R.string.error_passwords_do_not_match
            else -> null
        }
        val vehicleTypeError = if (current.isDriver && current.vehicleType == null) {
            R.string.error_vehicle_type_required
        } else {
            null
        }
        var valid = listOf(nameError, phoneError, passwordError, confirmError).all { it == null }
        if (vehicleTypeError != null) {
            _form.update { it.copy(formError = vehicleTypeError) }
            valid = false
        }
        if (!valid) {
            _form.update {
                it.copy(
                    nameError = nameError,
                    phoneError = phoneError,
                    passwordError = passwordError,
                    confirmError = confirmError,
                    formError = vehicleTypeError ?: it.formError,
                )
            }
            return
        }
        _form.update { it.copy(isSubmitting = true, formError = null, formErrorCause = null) }
        viewModelScope.launch {
            register(
                name = current.name,
                phone = current.phone,
                password = current.password,
                isDriver = current.isDriver,
                vehicleType = current.vehicleType,
                vehiclePlate = current.vehiclePlate.ifBlank { null },
            ).onSuccess {
                _form.update { it.copy(isSubmitting = false, formErrorCause = null) }
                onSuccess()
            }.onFailure { e ->
                if (e is CancellationException) throw e
                _form.update {
                    it.copy(
                        isSubmitting = false,
                        formError = R.string.error_register_failed,
                        formErrorCause = e,
                    )
                }
            }
        }
    }
}

private fun phoneErrorResource(phone: String): Int? = when {
    phone.isBlank() -> R.string.error_phone_required
    !PhoneValidator.isValid(phone) -> R.string.error_phone_invalid
    else -> null
}

private fun passwordErrorResource(password: String): Int? = when {
    password.isEmpty() -> R.string.error_password_required
    password.length < PasswordValidator.MIN_LENGTH -> R.string.error_password_too_short
    else -> null
}
