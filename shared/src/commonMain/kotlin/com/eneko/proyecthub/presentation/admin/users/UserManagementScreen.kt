package com.eneko.proyecthub.presentation.admin.users

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eneko.proyecthub.domain.model.Profile
import com.eneko.proyecthub.domain.model.UserRole
import com.eneko.proyecthub.presentation.common.EmptyState
import com.eneko.proyecthub.presentation.common.PullToRefreshContainer
import com.eneko.proyecthub.presentation.common.UiStateContainer
import compose.icons.FeatherIcons
import compose.icons.feathericons.UserCheck
import compose.icons.feathericons.UserX

@Composable
fun UserManagementScreen(viewModel: UserManagementViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val banError by viewModel.banError.collectAsStateWithLifecycle()

    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(banError) {
        banError?.let {
            snackbar.showSnackbar(it)
            viewModel.dismissBanError()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 24.dp),
        ) {
            // ── Barra de filtros ──────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterChip(
                    selected = true,
                    onClick = { viewModel.setRoleFilter(null) },
                    label = { Text("Todos") },
                )
                FilterChip(
                    selected = false,
                    onClick = { viewModel.setRoleFilter(UserRole.DEVELOPER) },
                    label = { Text("Developers") },
                )
                FilterChip(
                    selected = false,
                    onClick = { viewModel.setRoleFilter(UserRole.COMPANY) },
                    label = { Text("Empresas") },
                )
                FilterChip(
                    selected = false,
                    onClick = { viewModel.setRoleFilter(UserRole.ADMIN) },
                    label = { Text("Admins") },
                )
                TextButton(onClick = { viewModel.setOrder(true) }) { Text("Más recientes") }
                TextButton(onClick = { viewModel.setOrder(false) }) { Text("Más antiguos") }
            }
            HorizontalDivider()

            PullToRefreshContainer(
                isRefreshing = isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                UiStateContainer(state) { users ->
                    if (users.isEmpty()) {
                        EmptyState(
                            title = "Sin usuarios",
                            description = "Ajusta los filtros para ver resultados.",
                            icon = "👤",
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(users, key = { it.id }) { profile ->
                                UserRow(
                                    profile = profile,
                                    onToggleBan = { viewModel.toggleBan(profile) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Fila de usuario en la tabla de gestión.
 *
 * - Avatar inicial del email como círculo de color.
 * - Email + chip de rol.
 * - Indicador "BANEADO" en rojo si corresponde.
 * - Botón de ban / unban con icono.
 */
@Composable
private fun UserRow(profile: Profile, onToggleBan: () -> Unit) {
    val isAdmin = profile.role == UserRole.ADMIN
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Avatar con inicial
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = if (profile.banned) MaterialTheme.colorScheme.errorContainer
                                else MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = profile.email.first().uppercaseChar().toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (profile.banned) MaterialTheme.colorScheme.onErrorContainer
                            else MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            // Email y rol
            Column(Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = profile.email,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                    )
                    if (profile.banned) {
                        Text(
                            text = "BANEADO",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.error, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = roleLabel(profile.role),
                    style = MaterialTheme.typography.labelSmall,
                    color = roleColor(profile.role),
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            // Botón ban / unban — no disponible sobre otros admins
            if (!isAdmin) {
                IconButton(onClick = onToggleBan) {
                    Icon(
                        painter = rememberVectorPainter(
                            if (profile.banned) FeatherIcons.UserCheck else FeatherIcons.UserX
                        ),
                        contentDescription = if (profile.banned) "Desbanear" else "Banear",
                        tint = if (profile.banned) MaterialTheme.colorScheme.primary
                               else MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

private fun roleLabel(role: UserRole): String = when (role) {
    UserRole.ADMIN -> "Administrador"
    UserRole.DEVELOPER -> "Developer"
    UserRole.COMPANY -> "Empresa"
}

@Composable
private fun roleColor(role: UserRole): Color = when (role) {
    UserRole.ADMIN -> MaterialTheme.colorScheme.tertiary
    UserRole.DEVELOPER -> MaterialTheme.colorScheme.primary
    UserRole.COMPANY -> MaterialTheme.colorScheme.secondary
}
