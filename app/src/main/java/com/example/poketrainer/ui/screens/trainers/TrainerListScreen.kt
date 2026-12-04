package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.EmptyView
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.TrainerCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerListScreen(
    viewModel: TrainerListViewModel,
    onTrainerClick: (Int) -> Unit,
    bottomBar: @Composable () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Entrenadores") }) },
        bottomBar = bottomBar,
    ) { padding ->
        when (val state = uiState) {
            is UiState.Loading -> LoadingView()
            is UiState.Error -> ErrorView(
                mensaje = state.message,
                onRetry = { viewModel.loadTrainers() },
                modifier = Modifier.padding(padding),
            )
            is UiState.Success -> {
                if (state.data.isEmpty()) {
                    EmptyView(mensaje = "No hay entrenadores registrados")
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                        items(state.data, key = { it.id }) { trainer ->
                            TrainerCard(trainer = trainer, onClick = { onTrainerClick(trainer.id) })
                        }
                    }
                }
            }
        }
    }
}
