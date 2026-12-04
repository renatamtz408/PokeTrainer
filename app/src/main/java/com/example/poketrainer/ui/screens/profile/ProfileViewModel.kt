package com.example.poketrainer.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.remote.dto.UpdateTrainerRequest
import com.example.poketrainer.data.repository.AuthRepository
import com.example.poketrainer.data.repository.TrainerRepository
import com.example.poketrainer.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val trainerRepository: TrainerRepository,
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<TrainerDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<TrainerDto>> = _uiState
    private val _fieldErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val fieldErrors: StateFlow<Map<String, String>> = _fieldErrors.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            val myId = tokenManager.trainerId.first()

            if (myId != null) {
                when (val result = trainerRepository.getTrainer(myId)) {
                    is ApiResult.Success -> _uiState.value = UiState.Success(result.data)
                    is ApiResult.Error -> _uiState.value = UiState.Error(result.message)
                }
            } else {
                _uiState.value = UiState.Error("No se encontró la sesión")
            }
        }
    }

    fun updateProfile(name: String?, email: String?, region: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _fieldErrors.value = emptyMap()
            val myId = tokenManager.trainerId.first() ?: return@launch
            val current = (_uiState.value as? UiState.Success)?.data
            val request = UpdateTrainerRequest(
                name = name?.trim()?.takeIf { it != current?.name },
                email = email?.trim()?.takeIf { it != current?.email },
                region = region?.trim()?.takeIf { it != current?.region },
            )
            if (request.name == null && request.email == null && request.region == null) return@launch

            when (val result = trainerRepository.updateTrainer(myId, request)) {
                is ApiResult.Success -> {
                    _fieldErrors.value = emptyMap()
                    _uiState.value = UiState.Success(result.data)
                    onSuccess()
                }
                is ApiResult.Error -> {
                    if (result.code == 422 && result.fieldErrors.isNotEmpty()) {
                        _fieldErrors.value = result.fieldErrors.mapNotNull { (field, messages) ->
                            messages.firstOrNull()?.let { field to it }
                        }.toMap()
                    } else {
                        _uiState.value = UiState.Error(result.message)
                    }
                }
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onLoggedOut()
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            val myId = tokenManager.trainerId.first()
            if (myId == null) {
                _uiState.value = UiState.Error("No se encontró la sesión del entrenador")
                return@launch
            }

            when (val result = trainerRepository.deleteTrainer(myId)) {
                is ApiResult.Success -> {
                    tokenManager.clear()
                    onDeleted()
                }
                is ApiResult.Error -> _uiState.value = UiState.Error(result.message)
            }
        }
    }
}
