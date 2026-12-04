package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokemonCard
import com.example.poketrainer.data.remote.dto.TrainerDto

@Composable
fun TrainerDetailScreen(
    viewModel: TrainerDetailViewModel,
    trainerId: Int
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is UiState.Loading -> {
            LoadingView()
        }
        is UiState.Error -> {
            ErrorView(
                mensaje = state.message,
                onRetry = { viewModel.loadTrainer(trainerId) }
            )
        }
        is UiState.Success -> {
            val trainer: TrainerDto = state.data

            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text(
                    text = trainer.name,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Región: ${trainer.region}",
                    style = MaterialTheme.typography.bodyLarge
                )

                val listaPokemons = trainer.pokemon ?: emptyList()

                if (listaPokemons.isNotEmpty()) {
                    Text(
                        text = "Equipo Pokémon:",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    LazyColumn {
                        items(listaPokemons) { poke ->
                            PokemonCard(
                                pokemon = poke,
                                onClick = { }
                            )
                        }
                    }
                }
            }
        }
    }
}