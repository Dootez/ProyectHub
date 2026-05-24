package com.eneko.proyecthub.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.eneko.proyecthub.presentation.common.ComingSoon
import com.eneko.proyecthub.presentation.company.publish.PublishProjectScreen
import com.eneko.proyecthub.presentation.company.publish.PublishProjectViewModel

internal object CompanyProjectsTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(index = 0u, title = "Mis ofertas")

    @Composable
    override fun Content() {
        // TODO(iteración 2): listar proyectos con GetMyProjectsUseCase y drill-down
        // a CandidatesScreen al pulsar uno. Por ahora, placeholder.
        ComingSoon(title = "Mis ofertas")
    }
}

internal object CompanyPublishTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(index = 1u, title = "Publicar")

    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val session = LocalSession.current
        val vm = remember(graph, session.userId) {
            PublishProjectViewModel(
                companyId = session.userId,
                createProject = graph.createProject,
                updateProject = graph.updateProject,
            )
        }
        PublishProjectScreen(viewModel = vm)
    }
}

internal object CompanyProfileTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(index = 2u, title = "Mi empresa")

    @Composable
    override fun Content() {
        // TODO(iteración 2): editar perfil con CompanyRepository.update + nuevo VM.
        ComingSoon(title = "Mi empresa")
    }
}
