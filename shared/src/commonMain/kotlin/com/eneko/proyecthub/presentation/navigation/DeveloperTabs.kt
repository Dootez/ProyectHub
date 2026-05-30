package com.eneko.proyecthub.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import cafe.adriel.voyager.transitions.SlideTransition
import com.eneko.proyecthub.presentation.developer.applications.MyApplicationsScreen
import com.eneko.proyecthub.presentation.developer.applications.MyApplicationsViewModel
import com.eneko.proyecthub.presentation.developer.feed.FeedRoute
import com.eneko.proyecthub.presentation.developer.profile.DeveloperProfileScreen
import com.eneko.proyecthub.presentation.developer.profile.DeveloperProfileViewModel

internal object DeveloperFeedTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(
            index = 0u,
            title = "Feed",
            icon = rememberVectorPainter(TabIcons.Feed),
        )

    @Composable
    override fun Content() {
        val navController = LocalNavigationController.current
        val session = LocalSession.current

        Navigator(
            // FeedRoute necesita graph + session para instanciar su ViewModel.
            // Los pasamos embebidos en el Screen vía LocalAppGraph / LocalSession,
            // que ya están disponibles por encima en la jerarquía.
            FeedRoute(developerId = session.userId)
        ) { navigator ->
            // Sincroniza el estado del Navigator interno con el TopAppBar global.
            SideEffect {
                navController.canGoBack = navigator.canPop
                navController.goBack = { navigator.pop() }
            }
            // Al destruir el tab (cambio de tab), limpiamos el estado.
            DisposableEffect(Unit) {
                onDispose {
                    navController.canGoBack = false
                    navController.screenTitle = ""
                    navController.goBack = {}
                }
            }
            SlideTransition(navigator)
        }
    }
}

internal object DeveloperApplicationsTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(
            index = 1u,
            title = "Postulaciones",
            icon = rememberVectorPainter(TabIcons.Applications),
        )

    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val session = LocalSession.current
        val vm = remember(graph, session.userId) {
            MyApplicationsViewModel(
                developerId = session.userId,
                getApplications = graph.getMyApplications,
                getArchivedApplications = graph.getArchivedApplications,
                archiveApplication = graph.archiveApplication,
            )
        }
        MyApplicationsScreen(viewModel = vm)
    }
}

internal object DeveloperProfileTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(
            index = 2u,
            title = "Perfil",
            icon = rememberVectorPainter(TabIcons.Profile),
        )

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
