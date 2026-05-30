package com.eneko.proyecthub.presentation.developer.applications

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
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eneko.proyecthub.domain.model.ApplicationStatus
import com.eneko.proyecthub.domain.usecase.developer.DeveloperApplication
import com.eneko.proyecthub.presentation.common.EmptyState
import com.eneko.proyecthub.presentation.common.PullToRefreshContainer
import com.eneko.proyecthub.presentation.common.StatusBadge
import com.eneko.proyecthub.presentation.common.UiStateContainer
import com.eneko.proyecthub.presentation.developer.feed.formatDate
import compose.icons.FeatherIcons
import compose.icons.feathericons.Archive
import compose.icons.feathericons.RotateCcw

@Composable
fun MyApplicationsScreen(viewModel: MyApplicationsViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val archivedState by viewModel.archivedState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val showArchived by viewModel.showArchived.collectAsStateWithLifecycle()
    val archiveError by viewModel.archiveError.collectAsStateWithLifecycle()

    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(archiveError) {
        archiveError?.let {
            snackbarHost.showSnackbar(it)
            viewModel.dismissArchiveError()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHost) }) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            // Barra de filtros y acceso a archivados
            ApplicationsFilterBar(
                currentFilter = statusFilter,
                showArchived = showArchived,
                onFilterChange = viewModel::setStatusFilter,
                onToggleArchived = viewModel::toggleShowArchived,
            )

            PullToRefreshContainer(isRefreshing = isRefreshing, onRefresh = viewModel::refresh) {
                if (showArchived) {
                    // Vista de archivados
                    UiStateContainer(archivedState) { archived ->
                        if (archived.isEmpty()) {
                            EmptyState(
                                title = "Sin postulaciones archivadas",
                                description = "Archiva postulaciones que ya no te interesen para ordenar tu historial.",
                                icon = "🗄️",
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(archived, key = { it.application.id }) { item ->
                                    ApplicationCard(
                                        item = item,
                                        isArchived = true,
                                        onArchiveToggle = { viewModel.unarchive(item) },
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Vista activa con filtro
                    UiStateContainer(state) { items ->
                        val filtered = if (statusFilter == null) items
                            else items.filter { it.application.status == statusFilter }

                        if (filtered.isEmpty()) {
                            val emptyDesc = if (statusFilter != null)
                                "No hay postulaciones con ese estado. Prueba otro filtro."
                            else
                                "Explora el feed y aplica a tu primera oferta."
                            EmptyState(
                                title = "Sin postulaciones",
                                description = emptyDesc,
                                icon = "📩",
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(filtered, key = { it.application.id }) { item ->
                                    ApplicationCard(
                                        item = item,
                                        isArchived = false,
                                        onArchiveToggle = { viewModel.archive(item) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Barra de filtros por estado + acceso a la vista de archivados.
 *
 * Los chips filtran la lista activa sin consultar BBDD (filtrado local).
 * El botón de archivados conmuta la vista.
 */
@Composable
private fun ApplicationsFilterBar(
    currentFilter: ApplicationStatus?,
    showArchived: Boolean,
    onFilterChange: (ApplicationStatus?) -> Unit,
    onToggleArchived: () -> Unit,
) {
    // Estados relevantes para el developer (el resto los maneja la empresa)
    val filterableStatuses = listOf(
        null to "Todos",
        ApplicationStatus.UNREAD to "No leídas",
        ApplicationStatus.READ to "Leídas",
        ApplicationStatus.IN_PROGRESS to "En proceso",
        ApplicationStatus.ACCEPTED to "Aceptadas",
        ApplicationStatus.REJECTED to "Rechazadas",
    )

    Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (showArchived) "Archivadas" else "Postulaciones",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            // Botón para mostrar/ocultar archivados
            TextButton(onClick = onToggleArchived) {
                Icon(
                    painter = rememberVectorPainter(FeatherIcons.Archive),
                    contentDescription = null,
                    modifier = Modifier.padding(end = 4.dp),
                )
                Text(if (showArchived) "Ver activas" else "Archivadas")
            }
        }
        // Solo muestra los chips de filtro en la vista activa
        if (!showArchived) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                filterableStatuses.forEach { (status, label) ->
                    FilterChip(
                        selected = currentFilter == status,
                        onClick = { onFilterChange(status) },
                        label = { Text(label) },
                    )
                }
            }
        }
        HorizontalDivider(modifier = Modifier.padding(top = 4.dp))
    }
}

/**
 * Card de una postulación activa o archivada.
 *
 * Muestra:
 *  - Título de la oferta + badge de estado.
 *  - Descripción truncada de la oferta.
 *  - Fecha de última actualización de estado (updatedAt) o de creación.
 *  - Botón de archivo / restaurar.
 */
@Composable
private fun ApplicationCard(
    item: DeveloperApplication,
    isArchived: Boolean,
    onArchiveToggle: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.project.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                StatusBadge(item.application.status)
                // Icono de archivar / restaurar
                IconButton(onClick = onArchiveToggle) {
                    Icon(
                        painter = rememberVectorPainter(
                            if (isArchived) FeatherIcons.RotateCcw else FeatherIcons.Archive
                        ),
                        contentDescription = if (isArchived) "Restaurar" else "Archivar",
                    )
                }
            }
            Text(
                text = item.project.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp),
            )
            // Fecha de última actualización de estado (o creación como fallback)
            val dateLabel = item.application.updatedAt ?: item.application.createdAt
            dateLabel?.let { date ->
                Text(
                    text = "Actualizado: ${formatDate(date)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}
