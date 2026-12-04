package com.example.poketrainer.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey

enum class TopLevelDestination(
    val route: NavKey,
    val icon: ImageVector,
    val label: String
) {
    POKEMONS(PokemonListKey, Icons.Default.Home, "Mi Equipo"),
    TRAINERS(TrainerListKey, Icons.Default.Search, "Entrenadores"),
    PROFILE(ProfileKey, Icons.Default.Person, "Mi Perfil")
}