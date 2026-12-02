package com.example.poketrainer.ui.screens.splash

sealed interface SplashUiState {
    data object Loading : SplashUiState
    data class Result(val isLoggedIn: Boolean) : SplashUiState
}