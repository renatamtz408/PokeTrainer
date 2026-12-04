package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

private val TiposRapidos = listOf("fire", "water", "grass", "electric")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PokemonFormScreen(
    pokemonId: Int?,
    onBack: () -> Unit,
    onSaved: (Int) -> Unit,
    viewModel: PokemonFormViewModel = viewModel(
        key = "pokemon_form_${pokemonId ?: "new"}",
        factory = PokemonFormViewModel.factory(pokemonId),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val isEdit = pokemonId != null

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    LaunchedEffect(state.savedPokemonId) {
        state.savedPokemonId?.let(onSaved)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Editar Pokémon" else "Capturar Pokémon") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    state.errorMessage?.let { message ->
                        Text(message, color = MaterialTheme.colorScheme.error)
                    }
                    val nombreErr = state.fieldErrors["nombre"]
                    OutlinedTextField(
                        value = state.nombre,
                        onValueChange = viewModel::onNombreChange,
                        label = { Text("Nombre") },
                        isError = nombreErr != null,
                        singleLine = true,
                        supportingText = {
                            if (nombreErr != null) Text(nombreErr)
                            else if (isEdit && state.original != null && state.nombre.trim() != state.original!!.nombre) {
                                Text("Modificado")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    val tipoErr = state.fieldErrors["tipo"]
                    OutlinedTextField(
                        value = state.tipo,
                        onValueChange = viewModel::onTipoChange,
                        label = { Text(if (isEdit) "Tipo" else "Tipo (respaldo)") },
                        isError = tipoErr != null,
                        singleLine = true,
                        supportingText = {
                            if (tipoErr != null) Text(tipoErr)
                            else if (isEdit && state.original != null && state.tipo.trim() != state.original!!.tipo) {
                                Text("Modificado")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (!isEdit) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TiposRapidos.forEach { t ->
                                SuggestionChip(
                                    onClick = { viewModel.onTipoChange(t) },
                                    label = { Text(t) },
                                )
                            }
                        }
                    }

                    Text("Nivel: ${state.nivel}", style = MaterialTheme.typography.titleSmall)
                    Slider(
                        value = state.nivel.toFloat(),
                        onValueChange = { viewModel.onNivelChange(it.toInt()) },
                        valueRange = 1f..100f,
                        steps = 98,
                    )

                    if (isEdit) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { viewModel.onNivelChange(state.nivel - 1) },
                                modifier = Modifier.weight(1f),
                            ) { Text("-1") }
                            OutlinedButton(
                                onClick = { viewModel.onNivelChange(state.nivel + 1) },
                                modifier = Modifier.weight(1f),
                            ) { Text("+1") }
                            OutlinedButton(
                                onClick = { viewModel.onNivelChange(state.nivel + 5) },
                                modifier = Modifier.weight(1f),
                            ) { Text("+5") }
                        }
                    }

                    state.fieldErrors["nivel"]?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        onClick = viewModel::submit,
                        enabled = !state.isSaving && state.hasChanges,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Text(if (isEdit) "Guardar cambios" else "Capturar")
                        }
                    }
                }
            }
        }
    }
}
