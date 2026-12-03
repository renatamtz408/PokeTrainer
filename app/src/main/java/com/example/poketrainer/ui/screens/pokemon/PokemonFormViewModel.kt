package com.example.poketrainer.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.PokeTrainerApp
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.remote.dto.StorePokemonRequest
import com.example.poketrainer.data.remote.dto.UpdatePokemonRequest
import com.example.poketrainer.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonFormUiState(
    val nombre: String = "",
    val tipo: String = "",
    val nivel: Int = 1,
    val original: PokemonDto? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val savedPokemonId: Int? = null,
) {
    val isEdit: Boolean get() = original != null
    val hasChanges: Boolean
        get() = original == null ||
                nombre.trim() != original.nombre ||
                tipo.trim() != original.tipo ||
                nivel != original.nivel
}

class PokemonFormViewModel(
    private val pokemonId: Int?,
    private val repository: PokemonRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokemonFormUiState(isLoading = pokemonId != null))
    val uiState: StateFlow<PokemonFormUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        if (pokemonId != null) load(pokemonId)
    }

    fun load(id: Int? = pokemonId) {
        val targetId = id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.getPokemon(targetId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        nombre = res.data.nombre,
                        tipo = res.data.tipo,
                        nivel = res.data.nivel.coerceIn(1, 100),
                        original = res.data,
                        isLoading = false,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun onNombreChange(v: String) = _uiState.update {
        it.copy(nombre = v, fieldErrors = it.fieldErrors - "nombre", errorMessage = null)
    }

    fun onTipoChange(v: String) = _uiState.update {
        it.copy(tipo = v, fieldErrors = it.fieldErrors - "tipo", errorMessage = null)
    }

    fun onNivelChange(v: Int) = _uiState.update {
        it.copy(nivel = v.coerceIn(1, 100), fieldErrors = it.fieldErrors - "nivel", errorMessage = null)
    }

    fun submit() {
        val s = _uiState.value
        if (s.isSaving || s.isLoading) return

        val nombre = s.nombre.trim()
        val tipo = s.tipo.trim()
        val errors = mutableMapOf<String, String>()
        if (nombre.isEmpty()) errors["nombre"] = "El nombre es obligatorio"
        if (tipo.isEmpty()) errors["tipo"] = "El tipo es obligatorio"
        if (s.nivel !in 1..100) errors["nivel"] = "Nivel entre 1 y 100"

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, fieldErrors = emptyMap()) }

            if (pokemonId == null) {
                when (val res = repository.createPokemon(StorePokemonRequest(nombre, tipo, s.nivel))) {
                    is ApiResult.Success -> {
                        _uiState.update { it.copy(isSaving = false, savedPokemonId = res.data.id) }
                        _messages.emit("¡Capturaste a ${res.data.nombre}!")
                    }
                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                errorMessage = res.message,
                                fieldErrors = res.fieldErrors.mapValues { e -> e.value.firstOrNull().orEmpty() },
                            )
                        }
                        _messages.emit(res.message)
                    }
                }
            } else {
                val orig = s.original
                val req = UpdatePokemonRequest(
                    nombre = if (orig == null || nombre != orig.nombre) nombre else null,
                    tipo = if (orig == null || tipo != orig.tipo) tipo else null,
                    nivel = if (orig == null || s.nivel != orig.nivel) s.nivel else null,
                )
                when (val res = repository.updatePokemon(pokemonId, req)) {
                    is ApiResult.Success -> {
                        _uiState.update { it.copy(isSaving = false, original = res.data, savedPokemonId = res.data.id) }
                        _messages.emit("Cambios guardados")
                    }
                    is ApiResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                errorMessage = res.message,
                                fieldErrors = res.fieldErrors.mapValues { e -> e.value.firstOrNull().orEmpty() },
                            )
                        }
                        _messages.emit(res.message)
                    }
                }
            }
        }
    }

    companion object {
        fun factory(pokemonId: Int?): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                PokemonFormViewModel(pokemonId, app.container.pokemonRepository)
            }
        }
    }
}