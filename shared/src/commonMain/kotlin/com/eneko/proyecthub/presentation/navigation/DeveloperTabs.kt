package com.eneko.proyecthub.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.eneko.proyecthub.presentation.developer.applications.MyApplicationsScreen
import com.eneko.proyecthub.presentation.developer.applications.MyApplicationsViewModel
import com.eneko.proyecthub.presentation.developer.feed.HomeFeedScreen
import com.eneko.proyecthub.presentation.developer.feed.HomeFeedViewModel
import com.eneko.proyecthub.presentation.developer.profile.DeveloperProfileScreen
import com.eneko.proyecthub.presentation.developer.profile.DeveloperProfileViewModel

internal object DeveloperFeedTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(index = 0u, title = "Feed")

    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val vm = remember(graph) { HomeFeedViewModel(graph.getValidatedProjects) }
        HomeFeedScreen(viewModel = vm)
    }
}

internal object DeveloperApplicationsTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(index = 1u, title = "Postulaciones")

    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val session = LocalSession.current
        val vm = remember(graph, session.userId) {
            MyApplicationsViewModel(
                developerId = session.userId,
                getApplications = graph.getMyApplications,
            )
        }
        MyApplicationsScreen(viewModel = vm)
    }
}

internal object DeveloperProfileTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(index = 2u, title = "Perfil")

    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val session = LocalSession.current
        val vm = remember(graph, session.userId) {
            DeveloperProfileViewModel(
                developerId = session.userId,
                repository = graph.developerRepository,
                updateProfile = graph.updateDeveloperProfile,
            )
        }
        DeveloperProfileScreen(viewModel = vm)
    }
}
