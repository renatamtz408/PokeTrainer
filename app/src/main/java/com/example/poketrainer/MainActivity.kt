package com.example.poketrainer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poketrainer.data.repository.AuthRepository
import com.example.poketrainer.ui.screens.auth.LoginScreen
import com.example.poketrainer.ui.screens.auth.RegisterScreen
import com.example.poketrainer.ui.screens.splash.SplashScreen
import com.example.poketrainer.ui.theme.PokeTrainerTheme
import kotlinx.coroutines.launch

private enum class TempAuthRoute {
    Splash,
    Login,
    Register,
    HomeTest,
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as PokeTrainerApp

        setContent {
            PokeTrainerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TempAuthTestHost(
                        authRepository = app.container.authRepository,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}

@Composable
private fun TempAuthTestHost(
    authRepository: AuthRepository,
    modifier: Modifier = Modifier,
) {
    var route by rememberSaveable { mutableStateOf(TempAuthRoute.Splash) }
    val scope = rememberCoroutineScope()

    when (route) {
        TempAuthRoute.Splash -> {
            SplashScreen(
                onResult = { isLoggedIn ->
                    route = if (isLoggedIn) {
                        TempAuthRoute.HomeTest
                    } else {
                        TempAuthRoute.Login
                    }
                },
            )
        }

        TempAuthRoute.Login -> {
            LoginScreen(
                onLoggedIn = {
                    route = TempAuthRoute.HomeTest
                },
                onRegisterClick = {
                    route = TempAuthRoute.Register
                },
            )
        }

        TempAuthRoute.Register -> {
            RegisterScreen(
                onBack = {
                    route = TempAuthRoute.Login
                },
                onRegistered = {
                    route = TempAuthRoute.HomeTest
                },
            )
        }

        TempAuthRoute.HomeTest -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Sesión activa (prueba Issue #3)",
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        scope.launch {
                            authRepository.logout()
                            route = TempAuthRoute.Login
                        }
                    },
                ) {
                    Text("Cerrar sesión y probar Login")
                }
            }
        }
    }
}