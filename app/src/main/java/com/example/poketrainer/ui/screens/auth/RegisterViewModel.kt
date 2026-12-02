package com.example.poketrainer.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.PokeTrainerApp
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.RegisterRequest
import com.example.poketrainer.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update {
            it.copy(
                name = value,
                errorMessage = null,
                fieldErrors = it.fieldErrors - "name",
            )
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                errorMessage = null,
                fieldErrors = it.fieldErrors - "email",
            )
        }
    }

    fun onRegionChange(value: String) {
        _uiState.update {
            it.copy(
                region = value,
                errorMessage = null,
                fieldErrors = it.fieldErrors - "region",
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                errorMessage = null,
                fieldErrors = it.fieldErrors - "password" - "password_confirmation",
            )
        }
    }

    fun onPasswordConfirmationChange(value: String) {
        _uiState.update {
            it.copy(
                passwordConfirmation = value,
                errorMessage = null,
                fieldErrors = it.fieldErrors - "password_confirmation",
            )
        }
    }

    fun register() {
        val current = _uiState.value
        if (current.isLoading) return

        val trimmedName = current.name.trim()
        val trimmedEmail = current.email.trim()
        val errors = mutableMapOf<String, String>()

        if (trimmedName.isEmpty()) {
            errors["name"] = "El nombre es obligatorio."
        } else if (trimmedName.length > 255) {
            errors["name"] = "El nombre no puede superar los 255 caracteres."
        }

        if (trimmedEmail.isEmpty()) {
            errors["email"] = "El correo es obligatorio."
        } else if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            errors["email"] = "Ingresa un correo electrónico válido."
        }

        if (current.password.length < 8) {
            errors["password"] = "La contraseña debe tener al menos 8 caracteres."
        }

        if (current.passwordConfirmation.isEmpty()) {
            errors["password_confirmation"] = "Confirma tu contraseña."
        } else if (current.password != current.passwordConfirmation) {
            errors["password_confirmation"] = "Las contraseñas no coinciden"
        }

        if (errors.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    fieldErrors = errors,
                    errorMessage = null,
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    fieldErrors = emptyMap(),
                )
            }

            val request = RegisterRequest(
                name = trimmedName,
                email = trimmedEmail,
                password = current.password,
                password_confirmation = current.passwordConfirmation,
                region = current.region,
            )

            when (val result = authRepository.register(request)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRegistered = true,
                        )
                    }
                }

                is ApiResult.Error -> {
                    val mappedFieldErrors = result.fieldErrors.mapNotNull { (field, messages) ->
                        messages.firstOrNull()?.let { firstMsg -> field to firstMsg }
                    }.toMap()

                    val generalMessage = if (mappedFieldErrors.isEmpty()) result.message else null

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            fieldErrors = mappedFieldErrors,
                            errorMessage = generalMessage,
                        )
                    }
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                RegisterViewModel(app.container.authRepository)
            }
        }
    }
}