package com.example.poketrainer.ui.screens.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.ConfirmDialog
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.RegionDropdown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onLoggedOut: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val fieldErrors by viewModel.fieldErrors.collectAsState()
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var region by rememberSaveable { mutableStateOf("") }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var deleteConfirmation by rememberSaveable { mutableStateOf("") }

    when (val state = uiState) {
        is UiState.Loading -> Scaffold(bottomBar = bottomBar) { LoadingView() }
        is UiState.Error -> Scaffold(bottomBar = bottomBar) { padding ->
            ErrorView(
                mensaje = state.message,
                onRetry = { viewModel.loadProfile() },
                modifier = Modifier.padding(padding),
            )
        }
        is UiState.Success -> {
            val trainer = state.data
            LaunchedEffect(trainer) {
                name = trainer.name
                email = trainer.email
                region = trainer.region
            }
            val hasChanges = name.trim() != trainer.name || email.trim() != trainer.email || region != trainer.region

            Scaffold(
                topBar = { TopAppBar(title = { Text("Mi perfil") }) },
                bottomBar = bottomBar,
            ) { padding ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(trainer.name, style = MaterialTheme.typography.headlineSmall)
                    Text("${trainer.email} · ${trainer.pokemon_count ?: trainer.pokemon.orEmpty().size} Pokémon")
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre") },
                        isError = fieldErrors.containsKey("name"),
                        supportingText = { fieldErrors["name"]?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        isError = fieldErrors.containsKey("email"),
                        supportingText = { fieldErrors["email"]?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    RegionDropdown(selectedRegion = region, onRegionSelected = { region = it })
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = { viewModel.updateProfile(name, email, region) {} },
                        enabled = hasChanges,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Guardar cambios") }
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = { showLogoutDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Cerrar sesión")
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { showDeleteDialog = true; deleteConfirmation = "" }) {
                        Text("Eliminar mi cuenta", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (showLogoutDialog) {
                ConfirmDialog(
                    title = "Cerrar sesión",
                    message = "¿Estás seguro de que quieres salir?",
                    onConfirm = {
                        showLogoutDialog = false
                        viewModel.logout(onLoggedOut)
                    },
                    onDismiss = { showLogoutDialog = false },
                )
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Eliminar mi cuenta") },
                    text = {
                        Column {
                            Text("Esta acción elimina tu cuenta y tus Pokémon. Escribe ELIMINAR para continuar.")
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = deleteConfirmation,
                                onValueChange = { deleteConfirmation = it },
                                label = { Text("Confirmación") },
                                singleLine = true,
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(
                            enabled = deleteConfirmation == "ELIMINAR",
                            onClick = {
                                showDeleteDialog = false
                                viewModel.deleteAccount(onLoggedOut)
                            },
                        ) { Text("Eliminar cuenta") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
                    },
                )
            }
        }
    }
}
