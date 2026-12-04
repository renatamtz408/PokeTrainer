package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LevelBadge
import com.example.poketrainer.ui.components.PokemonSprite
import com.example.poketrainer.ui.components.TypeChip
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(
    viewModel: PokemonDetailViewModel,
    pokemonId: Int,
    onBack: () -> Unit,
    onEditClick: (Int) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isOwner by viewModel.isOwner.collectAsStateWithLifecycle()
    var showReleaseConfirmation by remember { mutableStateOf(false) }
    LaunchedEffect(pokemonId) { viewModel.loadPokemon(pokemonId) }

    if (showReleaseConfirmation) {
        AlertDialog(
            onDismissRequest = { showReleaseConfirmation = false },
            title = { Text("Liberar Pokémon") },
            text = { Text("¿Seguro que deseas liberar este Pokémon?") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    showReleaseConfirmation = false
                    (uiState as? UiState.Success)?.data?.let { viewModel.deletePokemon(it.id, onBack) }
                }) { Text("Liberar") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showReleaseConfirmation = false }) {
                    Text("Cancelar")
                }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle Pokémon") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
    ) { contentPadding ->
        when (val state = uiState) {
            is UiState.Loading -> Column(
                modifier = Modifier.fillMaxSize().padding(contentPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) { CircularProgressIndicator() }

            is UiState.Error -> ErrorView(
                mensaje = state.message,
                onRetry = { viewModel.loadPokemon(pokemonId) },
                modifier = Modifier.padding(contentPadding),
            )

            is UiState.Success -> {
                val pokemon = state.data
                Column(
                    modifier = Modifier.fillMaxSize().padding(contentPadding).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    PokemonSprite(spriteUrl = pokemon.sprite_url, size = 150.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(pokemon.nombre, style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    LevelBadge(nivel = pokemon.nivel)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pokemon.tipos.forEach { tipo -> TypeChip(tipo = tipo) }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Capturado: ${formatDate(pokemon.created_at)}")
                    Spacer(modifier = Modifier.height(24.dp))

                    if (isOwner) {
                        Button(onClick = { onEditClick(pokemon.id) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Editar Pokémon")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { showReleaseConfirmation = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        ) { Text("Liberar Pokémon") }
                    } else {
                        Text(
                            text = "Este Pokémon no te pertenece. No puedes editarlo ni liberarlo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}

fun formatDate(dateString: String?): String {
    if (dateString == null) return "Desconocida"
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        inputFormat.parse(dateString)?.let(outputFormat::format) ?: dateString
    } catch (_: Exception) {
        dateString
    }
}
