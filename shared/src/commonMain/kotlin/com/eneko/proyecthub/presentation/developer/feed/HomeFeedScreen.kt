package com.eneko.proyecthub.presentation.developer.feed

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.presentation.common.BudgetTag
import com.eneko.proyecthub.presentation.common.EmptyState
import com.eneko.proyecthub.presentation.common.UiStateContainer

@Composable
fun HomeFeedScreen(viewModel: HomeFeedViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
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
                items(projects, key = { it.id }) { ProjectCard(it) }
            }
        }
    }
}

@Composable
private fun ProjectCard(project: Project) {
    Card(Modifier.fillMaxWidth()) {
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
