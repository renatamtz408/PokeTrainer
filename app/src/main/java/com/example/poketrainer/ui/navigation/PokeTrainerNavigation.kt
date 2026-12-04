package com.example.poketrainer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.poketrainer.ui.screens.auth.LoginScreen
import com.example.poketrainer.ui.screens.auth.RegisterScreen
import com.example.poketrainer.ui.screens.splash.SplashScreen

@Composable
fun PokeTrainerNavigation() {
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
        }
    )
}