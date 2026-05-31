package com.eneko.proyecthub.presentation.admin.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eneko.proyecthub.domain.model.AdminMetrics
import com.eneko.proyecthub.presentation.common.UiStateContainer
import compose.icons.FeatherIcons
import compose.icons.feathericons.Briefcase
import compose.icons.feathericons.Clock
import compose.icons.feathericons.Users

@Composable
fun AdminDashboardScreen(viewModel: AdminDashboardViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    UiStateContainer(state, onRetry = viewModel::refresh) { metrics ->
        // Centrado con max-width para que en ventanas muy anchas no se estire.
        Box(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 900.dp)
                    .fillMaxWidth()
                    .padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                // ── Encabezado ────────────────────────────────────────────────
                Column {
                    Text(
                        text = "Panel de administración",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Resumen de actividad de la plataforma",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                // ── Fila de métricas ──────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    MetricCard(
                        label = "Developers",
                        value = metrics.totalDevelopers,
                        icon = FeatherIcons.Users,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    MetricCard(
                        label = "Empresas",
                        value = metrics.totalCompanies,
                        icon = FeatherIcons.Briefcase,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                    )
                    MetricCard(
                        label = "Total usuarios",
                        value = metrics.totalDevelopers + metrics.totalCompanies,
                        icon = FeatherIcons.Users,
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                    )
                    MetricCard(
                        label = "Proyectos totales",
                        value = metrics.totalProjects,
                        icon = FeatherIcons.Briefcase,
                        accentColor = Color(0xFF1976D2),
                        modifier = Modifier.weight(1f),
                    )
                }

                // ── Fila secundaria — pendientes ──────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    PendingCard(
                        pendingProjects = metrics.pendingProjects,
                        modifier = Modifier.weight(1f),
                    )
                    // Placeholder para futuras métricas
                    Spacer(Modifier.weight(3f))
                }
            }
        }
    }
}

/** Tarjeta de métrica principal con icono de color y número grande. */
@Composable
private fun MetricCard(
    label: String,
    value: Long,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(24.dp)) {
            // Icono con fondo de acento suave
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(accentColor.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = rememberVectorPainter(icon),
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

/** Tarjeta de proyectos pendientes de validación con indicador de urgencia. */
@Composable
private fun PendingCard(pendingProjects: Long, modifier: Modifier = Modifier) {
    val hasItems = pendingProjects > 0
    val accentColor = if (hasItems) Color(0xFFF57C00) else MaterialTheme.colorScheme.secondary
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (hasItems)
                MaterialTheme.colorScheme.tertiaryContainer
            else
                MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(24.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(accentColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = rememberVectorPainter(FeatherIcons.Clock),
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = pendingProjects.toString(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = if (hasItems) accentColor else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Pendientes de validar",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            if (hasItems) {
                Text(
                    text = "Revísalos en la pestaña Validar →",
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}
