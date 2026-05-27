package com.eneko.proyecthub.presentation.admin.validation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.presentation.common.EmptyState
import com.eneko.proyecthub.presentation.common.PullToRefreshContainer
import com.eneko.proyecthub.presentation.common.UiStateContainer

@Composable
fun ProjectValidationScreen(viewModel: ProjectValidationViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    PullToRefreshContainer(isRefreshing = isRefreshing, onRefresh = viewModel::refresh) {
        UiStateContainer(state) { projects ->
            if (projects.isEmpty()) {
                EmptyState(
                    title = "Sin tareas pendientes",
                    description = "No hay proyectos esperando validación. Vuelve más tarde.",
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(projects, key = { it.id }) { project ->
                        PendingProjectCard(
                            project = project,
                            onApprove = { viewModel.approve(project) },
                            onReject = { viewModel.reject(project) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PendingProjectCard(project: Project, onApprove: () -> Unit, onReject: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(project.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(project.description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
            if (project.techStack.isNotEmpty()) {
                Text(
                    text = project.techStack.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                OutlinedButton(onClick = onReject) { Text("Rechazar") }
                Button(onClick = onApprove) { Text("Aprobar") }
            }
        }
    }
}
