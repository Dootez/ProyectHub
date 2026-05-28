package com.eneko.proyecthub.presentation.company.candidates

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.ScreenKey
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.eneko.proyecthub.domain.model.ApplicationStatus
import com.eneko.proyecthub.domain.usecase.company.Candidate
import com.eneko.proyecthub.presentation.common.EmptyState
import com.eneko.proyecthub.presentation.common.PullToRefreshContainer
import com.eneko.proyecthub.presentation.common.StatusBadge
import com.eneko.proyecthub.presentation.common.UiStateContainer
import com.eneko.proyecthub.presentation.company.candidate.CandidateDetailRoute
import com.eneko.proyecthub.presentation.navigation.LocalAppGraph
import com.eneko.proyecthub.presentation.navigation.LocalNavigationController

/**
 * Pantalla de lista de candidatos de un proyecto.
 *
 * Errores de carga ([UiState.Error]) se muestran centrados en pantalla.
 * Errores puntuales de cambio de estado ([CandidatesViewModel.statusError])
 * se muestran como [Snackbar] para que la lista permanezca visible y la
 * empresa pueda reintentar sin recargar.
 */
@Composable
fun CandidatesScreen(
    viewModel: CandidatesViewModel,
    onOpenCandidate: (Candidate) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val statusError by viewModel.statusError.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    // Muestra el error de cambio de estado como Snackbar y luego lo descarta.
    LaunchedEffect(statusError) {
        statusError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissStatusError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        PullToRefreshContainer(
            isRefreshing = isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.padding(innerPadding),
        ) {
            UiStateContainer(state) { candidates ->
                if (candidates.isEmpty()) {
                    EmptyState(
                        title = "Sin candidatos",
                        description = "Cuando algún Developer postule, aparecerá aquí.",
                        icon = "👤",
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(candidates, key = { it.application.id }) { candidate ->
                            CandidateRow(
                                candidate = candidate,
                                onOpen = {
                                    viewModel.markLocallyAsRead(candidate)
                                    onOpenCandidate(candidate)
                                },
                                onStatusChange = { viewModel.changeStatus(candidate, it) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CandidateRow(
    candidate: Candidate,
    onOpen: () -> Unit,
    onStatusChange: (ApplicationStatus) -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val isUnread = candidate.application.status == ApplicationStatus.UNREAD
    // Las tarjetas no leídas se destacan con el color primario del contenedor
    // para que la empresa distinga de un vistazo las postulaciones nuevas.
    val cardColors = if (isUnread) {
        CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        )
    } else {
        CardDefaults.cardColors()
    }
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        colors = cardColors,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = candidate.developer.fullName,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = candidate.developer.contactEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StatusBadge(candidate.application.status)
            Box {
                TextButton(onClick = { menuOpen = true }) { Text("Cambiar") }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("En proceso") },
                        onClick = { menuOpen = false; onStatusChange(ApplicationStatus.IN_PROGRESS) },
                    )
                    DropdownMenuItem(
                        text = { Text("Aceptar") },
                        onClick = { menuOpen = false; onStatusChange(ApplicationStatus.ACCEPTED) },
                    )
                    DropdownMenuItem(
                        text = { Text("Rechazar") },
                        onClick = { menuOpen = false; onStatusChange(ApplicationStatus.REJECTED) },
                    )
                }
            }
        }
    }
}

/**
 * Voyager [Screen] del nivel 2 del drill-down de empresa
 * (`MyProjects → Candidates`). Empuja [CandidateDetailRoute] al pulsar un
 * candidato — y la transición `unread → read` ya la dispara el ViewModel
 * del detalle al instanciarse (ver `CandidateDetailViewModel`).
 */
data class CandidatesRoute(val projectId: Long) : Screen {
    override val key: ScreenKey = "candidates-$projectId"

    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val navigator = LocalNavigator.currentOrThrow
        val navController = LocalNavigationController.current

        // Registra el título de esta pantalla en el TopAppBar global.
        DisposableEffect(Unit) {
            navController.screenTitle = "Candidatos"
            onDispose { navController.screenTitle = "" }
        }

        val vm = remember(graph, projectId) {
            CandidatesViewModel(
                projectId = projectId,
                getCandidates = graph.getCandidates,
                updateStatus = graph.updateApplicationStatus,
            )
        }
        CandidatesScreen(
            viewModel = vm,
            // markLocallyAsRead ya se llama dentro de CandidatesScreen antes de
            // invocar este callback — no duplicar la llamada aquí.
            onOpenCandidate = { candidate ->
                navigator.push(
                    CandidateDetailRoute(
                        developerId = candidate.application.developerId,
                        projectId = projectId,
                    )
                )
            },
        )
    }
}
