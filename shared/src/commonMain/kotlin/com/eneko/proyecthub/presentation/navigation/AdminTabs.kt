package com.eneko.proyecthub.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.eneko.proyecthub.presentation.admin.dashboard.AdminDashboardScreen
import com.eneko.proyecthub.presentation.admin.dashboard.AdminDashboardViewModel
import com.eneko.proyecthub.presentation.admin.users.UserManagementScreen
import com.eneko.proyecthub.presentation.admin.users.UserManagementViewModel
import com.eneko.proyecthub.presentation.admin.validation.ProjectValidationScreen
import com.eneko.proyecthub.presentation.admin.validation.ProjectValidationViewModel

internal object AdminDashboardTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(index = 0u, title = "Dashboard")

    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val vm = remember(graph) { AdminDashboardViewModel(graph.getAdminMetrics) }
        AdminDashboardScreen(viewModel = vm)
    }
}

internal object AdminValidationTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(index = 1u, title = "Validar")

    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val vm = remember(graph) {
            ProjectValidationViewModel(graph.getPendingProjects, graph.validateProject)
        }
        ProjectValidationScreen(viewModel = vm)
    }
}

internal object AdminUsersTab : Tab {
    override val options: TabOptions
        @Composable
        get() = TabOptions(index = 2u, title = "Usuarios")

    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val vm = remember(graph) { UserManagementViewModel(graph.getUsers) }
        UserManagementScreen(viewModel = vm)
    }
}
