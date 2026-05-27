package com.eneko.proyecthub.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import cafe.adriel.voyager.navigator.CurrentScreen
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.eneko.proyecthub.presentation.company.profile.CompanyProfileRoute
import com.eneko.proyecthub.presentation.company.projects.MyProjectsRoute
import com.eneko.proyecthub.presentation.company.publish.PublishProjectScreen
import com.eneko.proyecthub.presentation.company.publish.PublishProjectViewModel

internal object CompanyProjectsTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(
            index = 0u,
            title = "Mis ofertas",
            icon = rememberVectorPainter(TabIcons.MyProjects),
        )

    @Composable
    override fun Content() {
        // Drill-down dentro del tab: MyProjects → Candidates → CandidateDetail.
        Navigator(MyProjectsRoute) { CurrentScreen() }
    }
}

internal object CompanyPublishTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(
            index = 1u,
            title = "Publicar",
            icon = rememberVectorPainter(TabIcons.Publish),
        )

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
        get() = TabOptions(
            index = 2u,
            title = "Mi empresa",
            icon = rememberVectorPainter(TabIcons.Company),
        )

    @Composable
    override fun Content() {
        CompanyProfileRoute.Content()
    }
}
