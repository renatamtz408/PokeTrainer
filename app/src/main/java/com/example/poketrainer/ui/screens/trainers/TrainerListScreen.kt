package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.EmptyView
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.TrainerCard

@Composable
fun TrainerListScreen (
    viewModel: TrainerListViewModel,
    onTrainerClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is UiState.Loading -> LoadingView()
        is UiState.Error -> ErrorView(mensaje = state.message, onRetry = { viewModel.loadTrainers()})
        is UiState.Success -> {
            val trainers = state.data
            if (trainers.isEmpty()) {
                EmptyView(mensaje = "No hay entrenadores registrados")
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(trainers) { trainer ->
                        TrainerCard(
                            trainer = trainer,
                            onClick = { onTrainerClick(trainer.id)}
                        )
                    }
                }
            }
        }
    }
}