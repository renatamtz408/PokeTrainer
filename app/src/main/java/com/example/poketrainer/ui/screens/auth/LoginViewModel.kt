package com.example.poketrainer.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.PokeTrainerApp
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                errorMessage = null,
                fieldErrors = it.fieldErrors - "email",
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                errorMessage = null,
                fieldErrors = it.fieldErrors - "password",
            )
        }
    }

    fun login() {
        val current = _uiState.value
        if (current.isLoading) return

        val trimmedEmail = current.email.trim()
        val errors = mutableMapOf<String, String>()

        if (trimmedEmail.isEmpty()) {
            errors["email"] = "El correo es obligatorio."
        } else if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            errors["email"] = "Ingresa un correo electrónico válido."
        }

        if (current.password.isEmpty()) {
            errors["password"] = "La contraseña es obligatoria."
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

            when (val result = authRepository.login(trimmedEmail, current.password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                        )
                    }
                }

                is ApiResult.Error -> {
                    val mappedFieldErrors = result.fieldErrors.mapNotNull { (field, messages) ->
                        messages.firstOrNull()?.let { firstMsg -> field to firstMsg }
                    }.toMap()

                    val generalMessage = when {
                        mappedFieldErrors.isNotEmpty() -> null
                        result.code == 401 -> "Las credenciales proporcionadas son incorrectas."
                        else -> result.message
                    }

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
                LoginViewModel(app.container.authRepository)
            }
        }
    }
}
