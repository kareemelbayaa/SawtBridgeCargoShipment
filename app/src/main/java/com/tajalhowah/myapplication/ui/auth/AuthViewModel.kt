package com.tajalhowah.myapplication.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.PasswordValidator
import com.tajalhowah.myapplication.domain.model.PhoneValidator
import com.tajalhowah.myapplication.domain.model.UserRole
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.usecase.LoginWithPhoneUseCase
import com.tajalhowah.myapplication.domain.usecase.LogoutUseCase
import com.tajalhowah.myapplication.domain.usecase.ObserveSessionUseCase
import com.tajalhowah.myapplication.domain.usecase.RegisterUseCase
import com.tajalhowah.myapplication.ui.components.LocaleHelper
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
    val phoneError: String? = null,
    val passwordError: String? = null,
    val formError: String? = null,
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
    val nameError: String? = null,
    val phoneError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    val formError: String? = null,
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
        val phoneError = PhoneValidator.errorMessage(current.phone)
        val passwordError = PasswordValidator.errorMessage(current.password)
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
                            formError = if (LocaleHelper.isArabicLocale()) "تعذر تسجيل الدخول" else "Failed to sign in",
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
        val nameError = if (current.name.isBlank()) (if (LocaleHelper.isArabicLocale()) "الاسم مطلوب" else "Name is required") else null
        val phoneError = PhoneValidator.errorMessage(current.phone)
        val passwordError = PasswordValidator.errorMessage(current.password)
        val confirmError = when {
            current.confirmPassword.isEmpty() -> if (LocaleHelper.isArabicLocale()) "تأكيد كلمة المرور مطلوب" else "Confirm password is required"
            current.confirmPassword != current.password -> if (LocaleHelper.isArabicLocale()) "كلمتا المرور غير متطابقتين" else "Passwords do not match"
            else -> null
        }
        val vehicleTypeError = if (current.isDriver && current.vehicleType == null) {
            if (LocaleHelper.isArabicLocale()) "اختر نوع المركبة للسائق" else "Select vehicle type for driver"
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
                        formError = if (LocaleHelper.isArabicLocale()) "تعذر إنشاء الحساب" else "Failed to create account",
                        formErrorCause = e,
                    )
                }
            }
        }
    }
}
