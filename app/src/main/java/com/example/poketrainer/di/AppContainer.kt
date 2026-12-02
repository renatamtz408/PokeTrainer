package com.example.poketrainer.di

import android.content.Context
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.NetworkModule
import com.example.poketrainer.data.remote.PokeApiService
import com.example.poketrainer.data.repository.AuthRepository
import com.example.poketrainer.data.repository.PokemonRepository
import com.example.poketrainer.data.repository.TrainerRepository

class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)
    private val api: PokeApiService = NetworkModule.createApi(tokenManager)

    val authRepository = AuthRepository(api, tokenManager)
    val trainerRepository = TrainerRepository(api, tokenManager)
    val pokemonRepository = PokemonRepository(api)
}