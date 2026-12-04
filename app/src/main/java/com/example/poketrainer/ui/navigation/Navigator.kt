package com.example.poketrainer.ui.navigation

import androidx.compose.runtime.mutableStateListOf
import androidx.navigation3.runtime.NavKey

class Navigator(initialKey: NavKey) {
    val backStack = mutableStateListOf<NavKey>(initialKey)

    fun navigate(key: NavKey) {
        backStack.add(key)
    }

    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }

    fun replaceAll(key: NavKey) {
        backStack.clear()
        backStack.add(key)
    }

    fun replaceTop(key: NavKey) {
        backStack.removeLastOrNull()
        backStack.add(key)
    }

    fun switchTab(tab: TopLevelDestination) {
        backStack.clear()
        backStack.add(PokemonListKey)
        if (tab.route != PokemonListKey) backStack.add(tab.route)
    }

}