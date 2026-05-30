package com.eneko.proyecthub.presentation.developer.feed

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.ScreenKey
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
    val appliedIds by viewModel.appliedProjectIds.collectAsStateWithLifecycle()
    val visitedIds by viewModel.visitedProjectIds.collectAsStateWithLifecycle()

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
                            ProjectCard(
                                project = project,
                                isApplied = project.id in appliedIds,
                                isVisited = project.id in visitedIds,
                                onClick = { onProjectClick(project) },
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Barra superior de filtros del feed.
 *  - Chips de nivel de experiencia en fila desplazable.
 *  - Campos de tecnologías y presupuesto mínimo en fila doble.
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
        mutableStateOf(filters.minBudget?.let { it.toLong().toString() } ?: "")
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Chips de nivel en fila horizontal desplazable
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
        // Campos de texto en dos columnas
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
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

/**
 * Tarjeta de oferta en el feed.
 *
 * Muestra etiquetas de estado de interacción del developer:
 *  - "Ya aplicado" → el developer ya tiene una postulación activa o archivada.
 *  - "Visitado"    → el developer abrió el detalle en esta sesión (no persiste).
 */
@Composable
private fun ProjectCard(
    project: Project,
    isApplied: Boolean,
    isVisited: Boolean,
    onClick: () -> Unit,
) {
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
            // Etiquetas de interacción del developer
            if (isApplied || isVisited) {
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isApplied) {
                        InteractionChip(label = "✓ Ya aplicado", color = Color(0xFF2E7D32))
                    } else if (isVisited) {
                        InteractionChip(label = "Visitado", color = MaterialTheme.colorScheme.secondary)
                    }
                }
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
            // Fecha de publicación
            project.createdAt?.let { date ->
                Text(
                    text = "Publicado: ${formatDate(date)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

/** Chip pequeño de interacción (visitado / ya aplicado). */
@Composable
private fun InteractionChip(label: String, color: Color) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White,
        modifier = Modifier
            .background(color, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

/**
 * Voyager [Screen] raíz del tab Feed.
 *
 * `developerId` se pasa al construir el Screen desde [DeveloperFeedTab] para
 * que el ViewModel pueda cargar las postulaciones del dev y marcar las tarjetas
 * que ya tiene postuladas.
 */
data class FeedRoute(val developerId: String) : Screen {
    override val key: ScreenKey = "feed-$developerId"

    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val navigator = LocalNavigator.currentOrThrow
        val vm = remember(graph, developerId) {
            HomeFeedViewModel(
                getProjects = graph.getValidatedProjects,
                applicationRepository = graph.applicationRepository,
                developerId = developerId,
            )
        }
        HomeFeedScreen(
            viewModel = vm,
            onProjectClick = { project ->
                vm.markVisited(project.id)
                navigator.push(ProjectDetailRoute(project.id))
            },
        )
    }
}

/** Formatea una fecha ISO-8601 a "dd/MM/yyyy" para mostrarlo en cards. */
internal fun formatDate(iso: String): String {
    // iso viene como "2024-05-12T10:30:00+00:00" o "2024-05-12T10:30:00Z"
    val datePart = iso.substringBefore('T')
    val parts = datePart.split('-')
    return if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else datePart
}
