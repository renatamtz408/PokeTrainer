package com.example.poketrainer.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object SplashKey : NavKey
@Serializable data object LoginKey : NavKey
@Serializable data object RegisterKey : NavKey
@Serializable data object PokemonListKey : NavKey
@Serializable data class PokemonDetailKey(val id: Int) : NavKey
@Serializable data object CreatePokemonKey : NavKey
@Serializable data class EditPokemonKey(val id: Int) : NavKey
@Serializable data object TrainerListKey : NavKey
@Serializable data class TrainerDetailKey(val id: Int) : NavKey
@Serializable data object ProfileKey : NavKey
