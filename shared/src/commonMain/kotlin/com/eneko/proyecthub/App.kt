package com.eneko.proyecthub

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.navigator.Navigator
import com.eneko.proyecthub.di.AppGraph
import com.eneko.proyecthub.presentation.auth.login.LoginScreen
import com.eneko.proyecthub.presentation.auth.login.LoginViewModel
import com.eneko.proyecthub.presentation.auth.signup.SignUpScreen
import com.eneko.proyecthub.presentation.auth.signup.SignUpViewModel
import com.eneko.proyecthub.presentation.navigation.LocalAppGraph
import com.eneko.proyecthub.presentation.navigation.LocalSession
import com.eneko.proyecthub.presentation.navigation.RoleHomeScreen
import com.eneko.proyecthub.presentation.theme.LocalDarkTheme
import com.eneko.proyecthub.presentation.theme.ProyectHubTheme

/**
 * Composable raíz.
 *
 * - Sin sesión: ofrece `LoginScreen` / `SignUpScreen` con un toggle.
 * - Con sesión: arranca un Voyager `Navigator` sobre [RoleHomeScreen], que
 *   monta el `TabNavigator` correspondiente al rol.
 *
 * Provee el [LocalAppGraph] y el [LocalDarkTheme] en todo el árbol para que
 * las pantallas accedan a casos de uso y al toggle de tema sin acoplamientos.
 */
@Composable
fun App(graph: AppGraph) {
    // El modo oscuro se inicializa siguiendo el sistema operativo y puede
    // togglarse manualmente desde el botón del TopAppBar.
    val systemDark = isSystemInDarkTheme()
    var darkTheme by remember { mutableStateOf(systemDark) }
    val toggleDark = { darkTheme = !darkTheme }

    ProyectHubTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(
            LocalAppGraph provides graph,
            LocalDarkTheme provides (darkTheme to toggleDark),
        ) {
            val session by graph.authRepository.session.collectAsStateWithLifecycle()
            var showSignUp by remember { mutableStateOf(false) }

            when (val current = session) {
                null -> AuthRoot(
                    showSignUp = showSignUp,
                    onToggle = { showSignUp = !showSignUp },
                )
                else -> CompositionLocalProvider(LocalSession provides current) {
                    Navigator(RoleHomeScreen)
                }
            }
        }
    }
}

@Composable
private fun AuthRoot(showSignUp: Boolean, onToggle: () -> Unit) {
    val graph = LocalAppGraph.current
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            if (showSignUp) {
                val vm = remember(graph) { SignUpViewModel(graph.signUp) }
                SignUpScreen(viewModel = vm, onRegistered = { /* session se actualiza solo */ })
            } else {
                val vm = remember(graph) { LoginViewModel(graph.signIn) }
                LoginScreen(viewModel = vm, onLoggedIn = { /* session se actualiza solo */ })
            }
        }
        TextButton(onClick = onToggle, modifier = Modifier.padding(8.dp)) {
            Text(if (showSignUp) "Volver a iniciar sesión" else "¿No tienes cuenta? Regístrate")
        }
    }
}
