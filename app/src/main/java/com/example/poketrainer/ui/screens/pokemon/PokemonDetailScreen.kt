package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LevelBadge
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokemonSprite
import com.example.poketrainer.ui.components.TypeChip
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun PokemonDetailScreen(
    viewModel: PokemonDetailViewModel,
    pokemonId: Int,
    onBack: () -> Unit,
    onEditClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isOwner by viewModel.isOwner.collectAsState()

    when (val state = uiState) {
        is UiState.Loading -> {
            LoadingView()
        }

        is UiState.Error -> {
            ErrorView(
                mensaje = state.message,
                onRetry = { viewModel.loadPokemon(pokemonId) }
            )
        }

        is UiState.Success -> {
            val pokemon = state.data

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PokemonSprite(spriteUrl = pokemon.sprite_url, size = 150.dp)

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = pokemon.nombre,
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                LevelBadge(nivel = pokemon.nivel)

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pokemon.tipos.forEach { tipo ->
                        TypeChip(tipo = tipo)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))


//                Text(
//                    //text = "Fecha de captura: ${formatDate(pokemon.created_at)}",
//                    style = MaterialTheme.typography.bodyMedium
//                )

                Spacer(modifier = Modifier.height(32.dp))

                if (isOwner) {
                    Button(
                        onClick = { onEditClick(pokemon.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Editar Pokémon")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { viewModel.deletePokemon(pokemon.id, onBack) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Liberar Pokémon")
                    }
                } else {
                    Text(
                        text = "Este Pokémon no te pertenece. No puedes editarlo ni liberarlo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

fun formatDate(dateString: String?): String {
    if (dateString == null) return "Desconocida"
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        if (date != null) outputFormat.format(date) else dateString
    } catch (e: Exception) {
        dateString
    }
}