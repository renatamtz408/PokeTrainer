package com.example.poketrainer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.ui.screens.auth.LoginScreen
import com.example.poketrainer.ui.screens.auth.RegisterScreen
import com.example.poketrainer.ui.screens.profile.ProfileScreen
import com.example.poketrainer.ui.screens.profile.ProfileViewModel
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailViewModel
import com.example.poketrainer.ui.screens.splash.SplashScreen
import com.example.poketrainer.ui.screens.trainers.TrainerDetailScreen
import com.example.poketrainer.ui.screens.trainers.TrainerDetailViewModel
import com.example.poketrainer.ui.screens.trainers.TrainerListScreen
import com.example.poketrainer.ui.screens.trainers.TrainerListViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PokeTrainerNavigation(
    container: AppContainer // Necesitamos esto para crear los ViewModels
) {
    val backStack = rememberNavBackStack(SplashKey)

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<SplashKey> {
                SplashScreen(
                    onResult = { isLoggedIn ->
                        backStack.clear()
                        backStack.add(if (isLoggedIn) PokemonListKey else LoginKey)
                    }
                )
            }

            entry<LoginKey> {
                LoginScreen(
                    onLoggedIn = {
                        backStack.clear()
                        backStack.add(PokemonListKey)
                    },
                    onRegisterClick = { backStack.add(RegisterKey) }
                )
            }

            entry<RegisterKey> {
                RegisterScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onRegistered = {
                        backStack.clear()
                        backStack.add(PokemonListKey)
                    }
                )
            }

            entry<TrainerListKey> {
                val vm: TrainerListViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                            @Suppress("UNCHECKED_CAST")
                            return TrainerListViewModel(container.trainerRepository) as T
                        }
                    }
                )
                TrainerListScreen(
                    viewModel = vm,
                    onTrainerClick = { id -> backStack.add(TrainerDetailKey(id)) }
                )
            }

            entry<TrainerDetailKey> { key ->
                val vm: TrainerDetailViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                            @Suppress("UNCHECKED_CAST")
                            return TrainerDetailViewModel(container.trainerRepository) as T
                        }
                    }
                )
                TrainerDetailScreen(viewModel = vm, trainerId = key.id)
            }

            entry<ProfileKey> {
                val vm: ProfileViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                            @Suppress("UNCHECKED_CAST")
                            return ProfileViewModel(
                                container.trainerRepository,
                                container.authRepository,
                                container.tokenManager
                            ) as T
                        }
                    }
                )
                ProfileScreen(
                    viewModel = vm,
                    onLoggedOut = {
                        backStack.clear()
                        backStack.add(LoginKey)
                    }
                )
            }
        }
    )
}