package com.eneko.proyecthub.presentation.company.projects

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.model.ProjectStatus
import com.eneko.proyecthub.presentation.developer.feed.formatDate
import com.eneko.proyecthub.presentation.common.BudgetTag
import com.eneko.proyecthub.presentation.common.EmptyState
import com.eneko.proyecthub.presentation.common.PullToRefreshContainer
import com.eneko.proyecthub.presentation.common.UiStateContainer
import com.eneko.proyecthub.presentation.company.candidates.CandidatesRoute
import com.eneko.proyecthub.presentation.navigation.LocalAppGraph
import com.eneko.proyecthub.presentation.navigation.LocalSession

@Composable
fun MyProjectsScreen(
    viewModel: MyProjectsViewModel,
    onProjectClick: (Project) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    PullToRefreshContainer(isRefreshing = isRefreshing, onRefresh = viewModel::refresh) {
        UiStateContainer(state) { projects ->
            if (projects.isEmpty()) {
                EmptyState(
                    title = "Sin ofertas publicadas",
                    description = "Crea tu primera oferta desde la pestaña Publicar.",
                    icon = "📋",
                )
            } else {
                val hasPending = projects.any { it.status == ProjectStatus.PENDING }
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (hasPending) {
                        item(key = "pending-banner") { PendingValidationBanner() }
                    }
                    items(projects, key = { it.id }) { project ->
                        ProjectListItem(project = project, onClick = { onProjectClick(project) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectListItem(project: Project, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = project.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProjectStatusChip(project.status)
                BudgetTag(project.budget)
            }
            if (project.techStack.isNotEmpty()) {
                Text(
                    text = project.techStack.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            project.createdAt?.let { date ->
                Text(
                    text = "Publicado: ${formatDate(date)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

/**
 * Aviso informativo cuando hay ofertas en estado `pending`. Explica
 * explícitamente que no son visibles para los developers hasta que un
 * administrador las apruebe — la causa #1 de confusión en el primer
 * uso de la app por parte de una empresa.
 */
@Composable
private fun PendingValidationBanner() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "Tus ofertas pendientes aún no son visibles",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Text(
                text = "Las ofertas con el chip naranja 'Pendiente de validar' esperan " +
                    "a que un administrador las apruebe. Hasta entonces no aparecen en " +
                    "el feed de los developers.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

/**
 * Chip de estado de moderación (no confundir con StatusBadge que es para
 * postulaciones). Los colores son semánticos del flujo de validación.
 */
@Composable
private fun ProjectStatusChip(status: ProjectStatus) {
    val (label, color) = when (status) {
        ProjectStatus.PENDING -> "Pendiente de validar" to Color(0xFFF57C00)
        ProjectStatus.VALIDATED -> "Validada" to Color(0xFF2E7D32)
        ProjectStatus.REJECTED -> "Rechazada" to Color(0xFFC62828)
    }
    Text(
        text = label,
        color = Color.White,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
            .background(color, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

/**
 * Voyager [Screen] raíz del tab "Mis ofertas". Empuja [CandidatesRoute]
 * al tocar un proyecto.
 */
data object MyProjectsRoute : Screen {
    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val session = LocalSession.current
        val navigator = LocalNavigator.currentOrThrow
        val vm = remember(graph, session.userId) {
            MyProjectsViewModel(
                companyId = session.userId,
                getMyProjects = graph.getMyProjects,
            )
        }
        MyProjectsScreen(
            viewModel = vm,
            onProjectClick = { project -> navigator.push(CandidatesRoute(project.id)) },
        )
    }
}
