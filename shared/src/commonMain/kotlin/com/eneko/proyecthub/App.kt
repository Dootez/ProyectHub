package com.eneko.proyecthub

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.navigator.Navigator
import com.eneko.proyecthub.di.AppGraph
import com.eneko.proyecthub.domain.model.UserRole
import com.eneko.proyecthub.presentation.auth.login.LoginScreen
import com.eneko.proyecthub.presentation.auth.login.LoginViewModel
import com.eneko.proyecthub.presentation.auth.signup.SignUpScreen
import com.eneko.proyecthub.presentation.auth.signup.SignUpViewModel
import com.eneko.proyecthub.presentation.navigation.LocalAppGraph
import com.eneko.proyecthub.presentation.navigation.LocalSession
import com.eneko.proyecthub.presentation.navigation.RoleHomeScreen
import com.eneko.proyecthub.presentation.theme.LocalDarkTheme
import com.eneko.proyecthub.presentation.theme.ProyectHubTheme
import kotlinx.coroutines.launch

/**
 * Composable raíz compartido entre Android y desktop.
 *
 * @param graph Grafo de dependencias de la app.
 * @param adminOnly Si `true` (desktop), solo se permite el acceso a usuarios
 *   con rol [UserRole.ADMIN]. Si alguien con otro rol se loga, se cierra
 *   la sesión y se muestra un mensaje aclaratorio. También oculta el toggle
 *   de registro (signup) ya que en desktop no se crean cuentas nuevas.
 */
@Composable
fun App(graph: AppGraph, adminOnly: Boolean = false) {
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
            var nonAdminError by remember { mutableStateOf<String?>(null) }
            val scope = rememberCoroutineScope()

            // En modo admin-only: si la sesión es de un no-admin, la cerramos.
            LaunchedEffect(session) {
                if (adminOnly && session != null && session!!.role != UserRole.ADMIN) {
                    nonAdminError = "Esta aplicación es solo para administradores."
                    scope.launch { graph.signOut() }
                } else if (session != null) {
                    nonAdminError = null
                }
            }

            when (val current = session) {
                null -> AuthRoot(
                    showSignUp = showSignUp && !adminOnly,
                    adminOnly = adminOnly,
                    nonAdminError = nonAdminError,
                    onToggle = { if (!adminOnly) showSignUp = !showSignUp },
                )
                else -> CompositionLocalProvider(LocalSession provides current) {
                    Navigator(RoleHomeScreen)
                }
            }
        }
    }
}

@Composable
private fun AuthRoot(
    showSignUp: Boolean,
    adminOnly: Boolean,
    nonAdminError: String?,
    onToggle: () -> Unit,
) {
    val graph = LocalAppGraph.current
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            if (showSignUp) {
                val vm = remember(graph) { SignUpViewModel(graph.signUp) }
                SignUpScreen(viewModel = vm, onRegistered = { })
            } else {
                val vm = remember(graph) { LoginViewModel(graph.signIn) }
                LoginScreen(viewModel = vm, onLoggedIn = { }, adminOnly = adminOnly)
            }
        }

        // Mostrar error de acceso denegado (p. ej. usuario no-admin en desktop)
        nonAdminError?.let { msg ->
            Text(
                text = msg,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
            )
        }

        // En modo admin-only no hay toggle de registro
        if (!adminOnly) {
            TextButton(onClick = onToggle, modifier = Modifier.padding(8.dp)) {
                Text(if (showSignUp) "Volver a iniciar sesión" else "¿No tienes cuenta? Regístrate")
            }
        }
    }
}
