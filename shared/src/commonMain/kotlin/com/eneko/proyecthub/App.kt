package com.eneko.proyecthub

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eneko.proyecthub.di.AppGraph
import com.eneko.proyecthub.domain.model.Session
import com.eneko.proyecthub.domain.model.UserRole
import com.eneko.proyecthub.presentation.admin.dashboard.AdminDashboardScreen
import com.eneko.proyecthub.presentation.admin.dashboard.AdminDashboardViewModel
import com.eneko.proyecthub.presentation.auth.login.LoginScreen
import com.eneko.proyecthub.presentation.auth.login.LoginViewModel
import com.eneko.proyecthub.presentation.auth.signup.SignUpScreen
import com.eneko.proyecthub.presentation.auth.signup.SignUpViewModel
import com.eneko.proyecthub.presentation.company.publish.PublishProjectScreen
import com.eneko.proyecthub.presentation.company.publish.PublishProjectViewModel
import com.eneko.proyecthub.presentation.developer.feed.HomeFeedScreen
import com.eneko.proyecthub.presentation.developer.feed.HomeFeedViewModel
import kotlinx.coroutines.launch

/**
 * Ruta raíz mínima de la app. No usamos librería de navegación todavía —
 * un `when` sobre el estado de sesión y un `mutableStateOf` para alternar
 * Login/SignUp es suficiente para arrancar.
 *
 * Sin sesión → Login (o SignUp si el usuario lo pide).
 * Con sesión → pantalla principal según [UserRole]:
 *  - DEVELOPER → feed de proyectos validados
 *  - COMPANY   → formulario de publicación de oferta
 *  - ADMIN     → dashboard con métricas RPC
 *
 * Cuando crezca la app (varias pantallas por rol, deep links, back stack
 * persistente), migramos a Voyager / Decompose / navigation-compose.
 */
@Composable
fun App(graph: AppGraph) {
    MaterialTheme {
        val session by graph.authRepository.session.collectAsStateWithLifecycle()
        var showSignUp by remember { mutableStateOf(false) }

        when (val current = session) {
            null -> AuthRoot(
                graph = graph,
                showSignUp = showSignUp,
                onToggle = { showSignUp = !showSignUp },
            )
            else -> AuthenticatedRoot(graph = graph, session = current)
        }
    }
}

@Composable
private fun AuthRoot(graph: AppGraph, showSignUp: Boolean, onToggle: () -> Unit) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedRoot(graph: AppGraph, session: Session) {
    val scope = rememberCoroutineScope()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(roleTitle(session)) },
                actions = {
                    TextButton(onClick = { scope.launch { graph.signOut() } }) {
                        Text("Salir")
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (session.role) {
                UserRole.DEVELOPER -> {
                    val vm = remember(graph) { HomeFeedViewModel(graph.getValidatedProjects) }
                    HomeFeedScreen(viewModel = vm)
                }
                UserRole.COMPANY -> {
                    val vm = remember(graph, session.userId) {
                        PublishProjectViewModel(
                            companyId = session.userId,
                            createProject = graph.createProject,
                            updateProject = graph.updateProject,
                        )
                    }
                    PublishProjectScreen(viewModel = vm)
                }
                UserRole.ADMIN -> {
                    val vm = remember(graph) { AdminDashboardViewModel(graph.getAdminMetrics) }
                    AdminDashboardScreen(viewModel = vm)
                }
            }
        }
    }
}

private fun roleTitle(session: Session): String = when (session.role) {
    UserRole.DEVELOPER -> "Mi feed de proyectos"
    UserRole.COMPANY -> "Publicar oferta"
    UserRole.ADMIN -> "Panel de admin"
}

