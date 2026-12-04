package com.example.poketrainer.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.*

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onLoggedOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("") }

    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    when (val state = uiState) {
        is UiState.Loading -> LoadingView()
        is UiState.Error -> ErrorView(mensaje = state.message, onRetry = { viewModel.loadProfile() })
        is UiState.Success -> {
            val trainer = state.data
            LaunchedEffect(trainer) {
                name = trainer.name
                email = trainer.email
                region = trainer.region
            }

            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Mi Perfil", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                RegionDropdown(
                    selectedRegion = region,
                    onRegionSelected = { region = it }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.updateProfile(name, email, region) { } },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Guardar Cambios")
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cerrar Sesión")
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { showDeleteDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Eliminar Cuenta")
                }
            }

            if (showLogoutDialog) {
                ConfirmDialog(
                    title = "Cerrar Sesión",
                    message = "¿Estás seguro de que quieres salir?",
                    onConfirm = {
                        showLogoutDialog = false
                        viewModel.logout(onLoggedOut)
                    },
                    onDismiss = { showLogoutDialog = false }
                )
            }

            if (showDeleteDialog) {
                ConfirmDialog(
                    title = "Eliminar Cuenta",
                    message = "Esta acción es permanente. ¿Seguro que quieres borrar tu cuenta?",
                    onConfirm = {
                        showDeleteDialog = false
                        viewModel.deleteAccount { onLoggedOut() }
                    },
                    onDismiss = { showDeleteDialog = false }
                )
            }
        }
    }
}