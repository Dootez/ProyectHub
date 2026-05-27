package com.eneko.proyecthub.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import com.eneko.proyecthub.domain.model.UserRole
import kotlinx.coroutines.launch

/**
 * Pantalla raíz tras login. Voyager [Screen] que monta un [TabNavigator] con
 * los tabs propios del rol y un `Scaffold` con `TopAppBar` (título dinámico
 * por tab + botón Salir) y `NavigationBar` (bottom tabs).
 */
internal data object RoleHomeScreen : Screen {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val session = LocalSession.current
        val scope = rememberCoroutineScope()
        val tabs: List<Tab> = remember(session.role) { tabsFor(session.role) }
        var showLogoutConfirm by remember { mutableStateOf(false) }

        TabNavigator(tabs.first()) {
            Scaffold(
                topBar = {
                    val current = LocalTabNavigator.current.current
                    TopAppBar(
                        title = { Text(current.options.title) },
                        actions = {
                            TextButton(onClick = { showLogoutConfirm = true }) {
                                Text("Salir")
                            }
                        },
                    )
                },
                bottomBar = {
                    NavigationBar {
                        val tabNav = LocalTabNavigator.current
                        tabs.forEach { tab ->
                            NavigationBarItem(
                                selected = tabNav.current.key == tab.key,
                                onClick = { tabNav.current = tab },
                                label = { Text(tab.options.title) },
                                icon = {
                                    val painter = tab.options.icon
                                    if (painter != null) {
                                        Icon(
                                            painter = painter,
                                            contentDescription = tab.options.title,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    } else {
                                        Text(tab.options.title.take(1))
                                    }
                                },
                            )
                        }
                    }
                },
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    CurrentTab()
                }
            }

            if (showLogoutConfirm) {
                AlertDialog(
                    onDismissRequest = { showLogoutConfirm = false },
                    title = { Text("¿Cerrar sesión?") },
                    text = { Text("Tendrás que volver a iniciar sesión para acceder.") },
                    confirmButton = {
                        TextButton(onClick = {
                            showLogoutConfirm = false
                            scope.launch { graph.signOut() }
                        }) { Text("Salir") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLogoutConfirm = false }) {
                            Text("Cancelar")
                        }
                    },
                )
            }
        }
    }

    private fun tabsFor(role: UserRole): List<Tab> = when (role) {
        UserRole.ADMIN -> listOf(AdminDashboardTab, AdminValidationTab, AdminUsersTab)
        UserRole.DEVELOPER -> listOf(DeveloperFeedTab, DeveloperApplicationsTab, DeveloperProfileTab)
        UserRole.COMPANY -> listOf(CompanyProjectsTab, CompanyPublishTab, CompanyProfileTab)
    }
}
