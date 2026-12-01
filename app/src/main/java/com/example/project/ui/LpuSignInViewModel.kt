package com.example.project.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.project.data.model.LpuProfileValidator
import com.example.project.data.model.LpuStudentProfile
import com.example.project.data.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LpuSignInFormState(
    val name: String = "",
    val regId: String = "",
    val email: String = "",
    val password: String = "",
    val selectedZone: String = LpuStudentProfile.DEFAULT_ZONE,
    val validation: LpuProfileValidator.ValidationResult = LpuProfileValidator.ValidationResult()
)

@HiltViewModel
class LpuSignInViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _formState = MutableStateFlow(LpuSignInFormState())
    val formState: StateFlow<LpuSignInFormState> = _formState.asStateFlow()

    init {
        viewModelScope.launch {
            val profile = userPreferencesRepository.studentProfile.first()
            if (profile.name.isNotBlank() || profile.regId.isNotBlank() || profile.email.isNotBlank()) {
                _formState.value = _formState.value.copy(
                    name = profile.name,
                    regId = profile.regId,
                    email = profile.email,
                    selectedZone = profile.hostelOrZone
                )
            }
        }
    }

    fun onNameChange(value: String) {
        _formState.value = _formState.value.copy(
            name = value,
            validation = _formState.value.validation.copy(nameError = null)
        )
    }

    fun onRegIdChange(value: String) {
        val filtered = value.filter { it.isDigit() }.take(8)
        _formState.value = _formState.value.copy(
            regId = filtered,
            validation = _formState.value.validation.copy(regIdError = null)
        )
    }

    fun onEmailChange(value: String) {
        _formState.value = _formState.value.copy(
            email = value,
            validation = _formState.value.validation.copy(emailError = null)
        )
    }

    fun onPasswordChange(value: String) {
        _formState.value = _formState.value.copy(
            password = value,
            validation = _formState.value.validation.copy(passwordError = null)
        )
    }

    fun onZoneSelected(zone: String) {
        _formState.value = _formState.value.copy(selectedZone = zone)
    }

    fun submitSignIn(onSuccess: () -> Unit) {
        val current = _formState.value
        val validation = LpuProfileValidator.validate(
            name = current.name,
            regId = current.regId,
            email = current.email,
            password = current.password
        )
        if (!validation.isValid) {
            _formState.value = current.copy(validation = validation)
            return
        }

        viewModelScope.launch {
            userPreferencesRepository.signInLpuStudent(
                name = current.name,
                regId = current.regId,
                email = current.email,
                hostelOrZone = current.selectedZone
            )
            onSuccess()
        }
    }

    fun continueAsGuest(onComplete: () -> Unit) {
        viewModelScope.launch {
            userPreferencesRepository.setOnboardingCompleted()
            onComplete()
        }
    }
}
