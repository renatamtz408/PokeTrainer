package com.example.poketrainer.ui.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.poketrainer.data.repository.AuthRepository
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.ui.screens.auth.LoginScreen
import com.example.poketrainer.ui.screens.auth.RegisterScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailViewModel
import com.example.poketrainer.ui.screens.pokemon.PokemonFormScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonListScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonListViewModel
import com.example.poketrainer.ui.screens.profile.ProfileScreen
import com.example.poketrainer.ui.screens.profile.ProfileViewModel
import com.example.poketrainer.ui.screens.splash.SplashScreen
import com.example.poketrainer.ui.screens.trainers.TrainerDetailScreen
import com.example.poketrainer.ui.screens.trainers.TrainerDetailViewModel
import com.example.poketrainer.ui.screens.trainers.TrainerListScreen
import com.example.poketrainer.ui.screens.trainers.TrainerListViewModel

@Composable
fun PokeTrainerNavigation(container: AppContainer) {
    val backStack = rememberNavBackStack(SplashKey)
    val isLoggedIn by container.authRepository.isLoggedIn.collectAsStateWithLifecycle(initialValue = true)
    LaunchedEffect(isLoggedIn, backStack.lastOrNull()) {
        when (backStack.lastOrNull()) {
            SplashKey, LoginKey, RegisterKey -> Unit
            else -> if (!isLoggedIn) {
                backStack.clear()
                backStack.add(LoginKey)
            }
        }
    }
    val selectedTab = when (backStack.lastOrNull()) {
        TrainerListKey -> TopLevelDestination.TRAINERS
        ProfileKey -> TopLevelDestination.PROFILE
        else -> TopLevelDestination.POKEMONS
    }
    val bottomBar: @Composable () -> Unit = {
        AppNavigationBar(selected = selectedTab) { destination ->
            backStack.clear()
            backStack.add(PokemonListKey)
            if (destination.route != PokemonListKey) backStack.add(destination.route)
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<SplashKey> {
                SplashScreen(onResult = { isLoggedIn ->
                    backStack.clear()
                    backStack.add(if (isLoggedIn) PokemonListKey else LoginKey)
                })
            }

            entry<LoginKey> {
                LoginScreen(
                    onLoggedIn = {
                        backStack.clear()
                        backStack.add(PokemonListKey)
                    },
                    onRegisterClick = { backStack.add(RegisterKey) },
                )
            }

            entry<RegisterKey> {
                RegisterScreen(
                    onBack = { backStack.removeLastOrNull() },
                    onRegistered = {
                        backStack.clear()
                        backStack.add(PokemonListKey)
                    },
                )
            }

            entry<PokemonListKey> {
                val vm: PokemonListViewModel = viewModel(factory = PokemonListViewModel.Factory)
                PokemonListScreen(
                    viewModel = vm,
                    onPokemonClick = { id -> backStack.add(PokemonDetailKey(id)) },
                    onAddClick = { backStack.add(CreatePokemonKey) },
                    bottomBar = bottomBar,
                )
            }

            entry<PokemonDetailKey> { key ->
                val vm: PokemonDetailViewModel = viewModel(
                    key = "pokemon_detail_${key.id}",
                    factory = viewModelFactory {
                        PokemonDetailViewModel(container.pokemonRepository, container.tokenManager)
                    },
                )
                PokemonDetailScreen(
                    viewModel = vm,
                    pokemonId = key.id,
                    onBack = { backStack.removeLastOrNull() },
                    onEditClick = { id -> backStack.add(EditPokemonKey(id)) },
                )
            }

            entry<CreatePokemonKey> {
                PokemonFormScreen(
                    pokemonId = null,
                    onBack = { backStack.removeLastOrNull() },
                    onSaved = { id ->
                        backStack.removeLastOrNull()
                        backStack.add(PokemonDetailKey(id))
                    },
                )
            }

            entry<EditPokemonKey> { key ->
                PokemonFormScreen(
                    pokemonId = key.id,
                    onBack = { backStack.removeLastOrNull() },
                    onSaved = { id ->
                        backStack.removeLastOrNull()
                        if (backStack.lastOrNull() is PokemonDetailKey) backStack.removeLastOrNull()
                        backStack.add(PokemonDetailKey(id))
                    },
                )
            }

            entry<TrainerListKey> {
                val vm: TrainerListViewModel = viewModel(
                    factory = viewModelFactory { TrainerListViewModel(container.trainerRepository) },
                )
                TrainerListScreen(
                    viewModel = vm,
                    onTrainerClick = { id -> backStack.add(TrainerDetailKey(id)) },
                    bottomBar = bottomBar,
                )
            }

            entry<TrainerDetailKey> { key ->
                val vm: TrainerDetailViewModel = viewModel(
                    key = "trainer_detail_${key.id}",
                    factory = viewModelFactory { TrainerDetailViewModel(container.trainerRepository) },
                )
                TrainerDetailScreen(
                    viewModel = vm,
                    trainerId = key.id,
                    onBack = { backStack.removeLastOrNull() },
                    onPokemonClick = { id -> backStack.add(PokemonDetailKey(id)) },
                )
            }

            entry<ProfileKey> {
                val vm: ProfileViewModel = viewModel(
                    factory = viewModelFactory {
                        ProfileViewModel(
                            container.trainerRepository,
                            container.authRepository,
                            container.tokenManager,
                        )
                    },
                )
                ProfileScreen(
                    viewModel = vm,
                    onLoggedOut = {
                        backStack.clear()
                        backStack.add(LoginKey)
                    },
                    bottomBar = bottomBar,
                )
            }
        },
    )
}

@Composable
private fun AppNavigationBar(
    selected: TopLevelDestination,
    onSelect: (TopLevelDestination) -> Unit,
) {
    NavigationBar {
        TopLevelDestination.values().forEach { destination ->
            NavigationBarItem(
                selected = destination == selected,
                onClick = { onSelect(destination) },
                icon = { Icon(destination.icon, contentDescription = null) },
                label = { Text(destination.label) },
            )
        }
    }
}

private inline fun <reified T : ViewModel> viewModelFactory(
    noinline initializer: () -> T,
): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = initializer() as VM
}
