package com.eneko.proyecthub.presentation.developer.feed

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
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
    val filters by viewModel.filters.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        FeedFilterBar(
            filters = filters,
            onFiltersChange = viewModel::updateFilters,
        )
        PullToRefreshContainer(isRefreshing = isRefreshing, onRefresh = viewModel::refresh) {
            UiStateContainer(state) { projects ->
                if (projects.isEmpty()) {
                    EmptyState(
                        title = "Sin proyectos disponibles",
                        description = "Ajusta los filtros o vuelve más tarde.",
                        icon = "🔍",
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
}

/**
 * Barra superior de filtros del feed. Combina:
 *  - Chips de nivel de experiencia (junior / mid / senior, exclusivos).
 *  - Campo de texto para presupuesto mínimo (numérico).
 *  - Campo de texto para skills (separadas por coma, se traducen al `cs.{...}`
 *    de PostgREST en la capa de datos).
 *
 * Cada cambio dispara `updateFilters` en el VM, que vuelve a hacer la query.
 */
@Composable
private fun FeedFilterBar(
    filters: FeedFilters,
    onFiltersChange: (FeedFilters) -> Unit,
) {
    var skillsInput by remember(filters.skills) {
        mutableStateOf(filters.skills.joinToString(", "))
    }
    var budgetInput by remember(filters.minBudget) {
        mutableStateOf(filters.minBudget?.let { "%.0f".formatLikeCsv(it) } ?: "")
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Chips de nivel de experiencia en fila desplazable para evitar overflow.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ExperienceChip("Todos", selected = filters.experienceLevel == null) {
                onFiltersChange(filters.copy(experienceLevel = null))
            }
            ExperienceChip("Junior", selected = filters.experienceLevel == "junior") {
                onFiltersChange(filters.copy(experienceLevel = "junior"))
            }
            ExperienceChip("Mid", selected = filters.experienceLevel == "mid") {
                onFiltersChange(filters.copy(experienceLevel = "mid"))
            }
            ExperienceChip("Senior", selected = filters.experienceLevel == "senior") {
                onFiltersChange(filters.copy(experienceLevel = "senior"))
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = skillsInput,
                onValueChange = { value ->
                    skillsInput = value
                    onFiltersChange(
                        filters.copy(
                            skills = value.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        )
                    )
                },
                label = { Text("Tecnologías") },
                placeholder = { Text("Kotlin, Ktor…") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = budgetInput,
                onValueChange = { value ->
                    budgetInput = value.filter { it.isDigit() }
                    onFiltersChange(filters.copy(minBudget = budgetInput.toDoubleOrNull()))
                },
                label = { Text("Presupuesto mín.") },
                placeholder = { Text("€") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
        HorizontalDivider()
    }
}

@Composable
private fun ExperienceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(label) })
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
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

/**
 * Voyager [Screen] raíz del tab Feed. Inyecta el ViewModel desde
 * [LocalAppGraph] y empuja [ProjectDetailRoute] cuando el usuario tapea
 * una tarjeta.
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

// `String.format("%.0f", d)` no está en commonMain — implementamos un mini
// formateador para mostrar el presupuesto sin decimales en el text field.
private fun String.formatLikeCsv(value: Double): String = value.toLong().toString()
