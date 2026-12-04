package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokemonCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerDetailScreen(
    viewModel: TrainerDetailViewModel,
    trainerId: Int,
    onBack: () -> Unit,
    onPokemonClick: (Int) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(trainerId) { viewModel.loadTrainer(trainerId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Entrenador") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
    ) { contentPadding ->
        when (val state = uiState) {
            is UiState.Loading -> LoadingView()
            is UiState.Error -> ErrorView(
                mensaje = state.message,
                onRetry = { viewModel.loadTrainer(trainerId) },
                modifier = Modifier.padding(contentPadding),
            )
            is UiState.Success -> {
                val trainer: TrainerDto = state.data
                Column(modifier = Modifier.fillMaxSize().padding(contentPadding).padding(16.dp)) {
                    Text(trainer.name, style = MaterialTheme.typography.headlineMedium)
                    Text("Región: ${trainer.region}", style = MaterialTheme.typography.bodyLarge)
                    Text("${trainer.pokemon_count ?: trainer.pokemon.orEmpty().size} Pokémon")
                    val pokemon = trainer.pokemon.orEmpty()
                    if (pokemon.isNotEmpty()) {
                        Text("Equipo Pokémon:", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp))
                        LazyColumn {
                            items(pokemon, key = { it.id }) { item ->
                                PokemonCard(pokemon = item, onClick = { onPokemonClick(item.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}
