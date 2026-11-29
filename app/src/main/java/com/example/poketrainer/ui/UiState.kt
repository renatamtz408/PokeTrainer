package com.example.poketrainer.ui

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>

    // cuando los datos llegan se guardan en data
    data class Success<T>(val data: T) : UiState<T>

    // si hay un error al cargar trae el mensaje y, si hubo, el código HTTP ej 404
    data class Error(val message: String, val code: Int? = null) : UiState<Nothing>
}