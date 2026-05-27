package com.eneko.proyecthub.presentation.developer.feed

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.presentation.common.BudgetTag
import com.eneko.proyecthub.presentation.common.EmptyState
import com.eneko.proyecthub.presentation.common.PullToRefreshContainer
import com.eneko.proyecthub.presentation.common.UiStateContainer
import com.eneko.proyecthub.presentation.developer.detail.ProjectDetailRoute
import com.eneko.proyecthub.presentation.navigation.LocalAppGraph

@Composable
fun HomeFeedScreen(
    viewModel: HomeFeedViewModel,
    onProjectClick: (Project) -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    PullToRefreshContainer(isRefreshing = isRefreshing, onRefresh = viewModel::refresh) {
        UiStateContainer(state) { projects ->
            if (projects.isEmpty()) {
                EmptyState(
                    title = "Sin proyectos disponibles",
                    description = "Ajusta los filtros o vuelve más tarde.",
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(projects, key = { it.id }) { project ->
                        ProjectCard(project = project, onClick = { onProjectClick(project) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectCard(project: Project, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                BudgetTag(project.budget)
            }
            Text(
                text = "Nivel: ${project.experienceLevel}",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 6.dp),
            )
            if (project.techStack.isNotEmpty()) {
                Text(
                    text = project.techStack.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Text(
                text = project.description,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

/**
 * Voyager [Screen] raíz del tab Feed. Inyecta el ViewModel desde
 * [LocalAppGraph] y empuja [ProjectDetailRoute] cuando el usuario tapea
 * una tarjeta. La pantalla composable en sí queda libre de Voyager: lo
 * único que necesita es la lista de proyectos y el callback de click.
 */
data object FeedRoute : Screen {
    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val navigator = LocalNavigator.currentOrThrow
        val vm = remember(graph) { HomeFeedViewModel(graph.getValidatedProjects) }
        HomeFeedScreen(
            viewModel = vm,
            onProjectClick = { project -> navigator.push(ProjectDetailRoute(project.id)) },
        )
    }
}
