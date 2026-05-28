package com.eneko.proyecthub.presentation.company.candidate

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.ScreenKey
import com.eneko.proyecthub.domain.model.DeveloperProfile
import com.eneko.proyecthub.presentation.common.UiStateContainer
import com.eneko.proyecthub.presentation.navigation.LocalAppGraph
import com.eneko.proyecthub.presentation.navigation.LocalNavigationController

/**
 * Pantalla con el CV del candidato. No tiene TopAppBar propio: el título
 * "CV del candidato" y el botón de volver los gestiona el Scaffold global
 * de [com.eneko.proyecthub.presentation.navigation.RoleHomeScreen] a través
 * de [LocalNavigationController].
 */
@Composable
fun CandidateDetailScreen(viewModel: CandidateDetailViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    UiStateContainer(state) { dev ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(dev.fullName, style = MaterialTheme.typography.headlineSmall)
            Text(dev.contactEmail, style = MaterialTheme.typography.bodyMedium)
            if (dev.phone.isNotBlank()) Text("Tel: ${dev.phone}", style = MaterialTheme.typography.bodyMedium)

            CvSection(dev)
        }
    }
}

/**
 * Voyager [Screen] del nivel 3 del drill-down de empresa
 * (`MyProjects → Candidates → CandidateDetail`). Al instanciar el ViewModel
 * automáticamente se dispara la transición `unread → read` vía
 * `ViewCandidateProfileUseCase`.
 */
data class CandidateDetailRoute(
    val developerId: String,
    val projectId: Long,
) : Screen {
    override val key: ScreenKey = "candidate-detail-$developerId-$projectId"

    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val navController = LocalNavigationController.current

        // Registra el título de esta pantalla en el TopAppBar global.
        DisposableEffect(Unit) {
            navController.screenTitle = "CV del candidato"
            onDispose { navController.screenTitle = "" }
        }

        val vm = remember(graph, developerId, projectId) {
            CandidateDetailViewModel(
                developerId = developerId,
                projectId = projectId,
                viewCandidateProfile = graph.viewCandidateProfile,
            )
        }
        CandidateDetailScreen(viewModel = vm)
    }
}

@Composable
private fun CvSection(dev: DeveloperProfile) {
    HorizontalDivider(Modifier.padding(vertical = 12.dp))
    if (dev.experience.isNotEmpty()) {
        Text("Experiencia", style = MaterialTheme.typography.titleMedium)
        dev.experience.forEach { exp ->
            Text("• ${exp.position} @ ${exp.company}", style = MaterialTheme.typography.bodyMedium)
            exp.period?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            exp.description?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
    if (dev.education.isNotEmpty()) {
        Text("Formación", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
        dev.education.forEach { e ->
            Text("• ${e.title} — ${e.institution}", style = MaterialTheme.typography.bodyMedium)
        }
    }
    if (dev.languages.isNotEmpty()) {
        Text("Idiomas", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
        Text(
            text = dev.languages.joinToString(" · ") { "${it.name} (${it.level})" },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    if (dev.certifications.isNotEmpty()) {
        Text("Certificaciones", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
        dev.certifications.forEach { c ->
            Text("• ${c.name}", style = MaterialTheme.typography.bodyMedium)
        }
    }
    if (dev.projects.isNotEmpty()) {
        Text("Proyectos", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
        dev.projects.forEach { p ->
            Text("• ${p.name}", style = MaterialTheme.typography.bodyMedium)
            p.description?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
    if (dev.interestLinks.isNotEmpty()) {
        Text("Enlaces", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
        dev.interestLinks.forEach { l ->
            Text("• ${l.label}: ${l.url}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
