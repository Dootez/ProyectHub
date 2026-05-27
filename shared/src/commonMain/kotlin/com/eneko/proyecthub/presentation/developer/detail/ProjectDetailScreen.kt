package com.eneko.proyecthub.presentation.developer.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.ScreenKey
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.presentation.common.BudgetTag
import com.eneko.proyecthub.presentation.common.UiStateContainer
import com.eneko.proyecthub.presentation.navigation.LocalAppGraph
import com.eneko.proyecthub.presentation.navigation.LocalSession

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
    viewModel: ProjectDetailViewModel,
    onBack: () -> Unit,
) {
    val projectState by viewModel.project.collectAsStateWithLifecycle()
    val applyState by viewModel.applyState.collectAsStateWithLifecycle()
    val snackbarHost = remember { SnackbarHostState() }

    // Cuando applyState llega a Success, dispara el Snackbar una vez.
    // Re-key por la propia referencia de applyState para no repetirlo.
    LaunchedEffect(applyState) {
        if (applyState is UiState.Success<*>) {
            snackbarHost.showSnackbar(
                "✅ Postulación enviada. La empresa la verá en su panel."
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de oferta") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Volver") }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHost) },
    ) { padding ->
        UiStateContainer(projectState, Modifier.padding(padding)) { project ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    BudgetTag(project.budget)
                }
                Text(
                    text = "Nivel: ${project.experienceLevel}",
                    style = MaterialTheme.typography.labelLarge,
                )
                if (project.techStack.isNotEmpty()) {
                    Text(
                        text = "Tecnologías: " + project.techStack.joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(project.description, style = MaterialTheme.typography.bodyLarge)

                ApplyBlock(
                    state = applyState,
                    onApply = viewModel::applyNow,
                )
            }
        }
    }
}

@Composable
private fun ApplyBlock(state: UiState<*>?, onApply: () -> Unit) {
    when (state) {
        is UiState.Success<*> -> {
            // El feedback de éxito sale por el Snackbar (ver ProjectDetailScreen).
            // El botón queda deshabilitado para evitar dobles postulaciones —
            // el constraint `unique_developer_project_application` también lo
            // rechazaría en BBDD, pero esto da feedback inmediato.
            Button(
                onClick = onApply,
                enabled = false,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            ) { Text("Ya te has postulado") }
        }
        is UiState.Error -> {
            Text(
                text = state.message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 16.dp),
            )
            Button(onClick = onApply, modifier = Modifier.fillMaxWidth()) {
                Text("Reintentar postulación")
            }
        }
        else -> Button(
            onClick = onApply,
            enabled = state !is UiState.Loading,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        ) {
            Text(if (state is UiState.Loading) "Enviando…" else "Postularme a esta oferta")
        }
    }
}

/**
 * Voyager [Screen] que envuelve la pantalla. `data class` para que cada
 * (projectId) tenga su propio state-saving en el back stack. `key` único por
 * id para que abrir dos proyectos distintos no comparta el ViewModel.
 */
data class ProjectDetailRoute(val projectId: Long) : Screen {
    override val key: ScreenKey = "project-detail-$projectId"

    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val session = LocalSession.current
        val navigator = LocalNavigator.currentOrThrow
        val vm = remember(projectId, session.userId) {
            ProjectDetailViewModel(
                projectId = projectId,
                developerId = session.userId,
                projects = graph.projectRepository,
                apply = graph.applyToProject,
            )
        }
        ProjectDetailScreen(viewModel = vm, onBack = { navigator.pop() })
    }
}
