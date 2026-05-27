package com.eneko.proyecthub.presentation.admin.users

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eneko.proyecthub.domain.model.UserRole
import com.eneko.proyecthub.presentation.common.EmptyState
import com.eneko.proyecthub.presentation.common.PullToRefreshContainer
import com.eneko.proyecthub.presentation.common.UiStateContainer

@Composable
fun UserManagementScreen(viewModel: UserManagementViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = { viewModel.setRoleFilter(null) }, label = { Text("Todos") })
            AssistChip(onClick = { viewModel.setRoleFilter(UserRole.DEVELOPER) }, label = { Text("Devs") })
            AssistChip(onClick = { viewModel.setRoleFilter(UserRole.COMPANY) }, label = { Text("Empresas") })
            AssistChip(onClick = { viewModel.setRoleFilter(UserRole.ADMIN) }, label = { Text("Admins") })
            AssistChip(onClick = { viewModel.setOrder(true) }, label = { Text("Recientes") })
        }
        PullToRefreshContainer(
            isRefreshing = isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.padding(top = 12.dp),
        ) {
        UiStateContainer(state) { users ->
            if (users.isEmpty()) {
                EmptyState(title = "Sin usuarios", description = "Ajusta los filtros para ver resultados.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(users, key = { it.id }) { p ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(p.email, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = p.role.name.lowercase().replaceFirstChar { it.titlecase() },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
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
