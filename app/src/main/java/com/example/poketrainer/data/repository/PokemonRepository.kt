package com.example.poketrainer.data.repository

import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.PokeApiService
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.remote.dto.StorePokemonRequest
import com.example.poketrainer.data.remote.dto.UpdatePokemonRequest
import com.example.poketrainer.data.safeApiCall
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface PokemonChange {
    data object Saved : PokemonChange
    data class Released(val id: Int) : PokemonChange
}

class PokemonRepository(
    private val api: PokeApiService,
) {
    private val _changes = MutableSharedFlow<PokemonChange>()
    val changes: SharedFlow<PokemonChange> = _changes.asSharedFlow()

    suspend fun getMyPokemon(page: Int = 1) = safeApiCall {
        api.getMyPokemon(page)
    }

    suspend fun getPokemon(id: Int): ApiResult<PokemonDto> {
        val result = safeApiCall { api.getPokemon(id) }
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data.data)
            is ApiResult.Error -> result
        }
    }

    suspend fun createPokemon(request: StorePokemonRequest): ApiResult<PokemonDto> {
        val result = safeApiCall { api.createPokemon(request) }
        return when (result) {
            is ApiResult.Success -> {
                _changes.emit(PokemonChange.Saved)
                ApiResult.Success(result.data.data)
            }
            is ApiResult.Error -> result
        }
    }

    suspend fun updatePokemon(id: Int, request: UpdatePokemonRequest): ApiResult<PokemonDto> {
        val result = safeApiCall { api.updatePokemon(id, request) }
        return when (result) {
            is ApiResult.Success -> {
                _changes.emit(PokemonChange.Saved)
                ApiResult.Success(result.data.data)
            }
            is ApiResult.Error -> result
        }
    }

    suspend fun deletePokemon(id: Int): ApiResult<Unit> {
        val result = safeApiCall { api.deletePokemon(id) }
        return when (result) {
            is ApiResult.Success -> {
                _changes.emit(PokemonChange.Released(id))
                ApiResult.Success(Unit)
            }
            is ApiResult.Error -> result
        }
    }
}