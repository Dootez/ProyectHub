package com.eneko.proyecthub.presentation.company.candidates

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eneko.proyecthub.domain.model.ApplicationStatus
import com.eneko.proyecthub.domain.usecase.company.Candidate
import com.eneko.proyecthub.presentation.common.EmptyState
import com.eneko.proyecthub.presentation.common.StatusBadge
import com.eneko.proyecthub.presentation.common.UiStateContainer

@Composable
fun CandidatesScreen(
    viewModel: CandidatesViewModel,
    onOpenCandidate: (Candidate) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    UiStateContainer(state) { candidates ->
        if (candidates.isEmpty()) {
            EmptyState(
                title = "Sin candidatos",
                description = "Cuando algún Developer postule, aparecerá aquí.",
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(candidates, key = { it.application.id }) { candidate ->
                    CandidateRow(
                        candidate = candidate,
                        onOpen = {
                            // Reflejo optimista del UPDATE → `read` que disparará el detalle.
                            viewModel.markLocallyAsRead(candidate)
                            onOpenCandidate(candidate)
                        },
                        onStatusChange = { viewModel.changeStatus(candidate, it) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CandidateRow(
    candidate: Candidate,
    onOpen: () -> Unit,
    onStatusChange: (ApplicationStatus) -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(candidate.developer.fullName, style = MaterialTheme.typography.titleSmall)
                Text(candidate.developer.contactEmail, style = MaterialTheme.typography.bodySmall)
            }
            StatusBadge(candidate.application.status)
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Outlined.MoreVert, contentDescription = "Cambiar estado")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("En proceso") },
                        onClick = { menuOpen = false; onStatusChange(ApplicationStatus.IN_PROGRESS) },
                    )
                    DropdownMenuItem(
                        text = { Text("Aceptar") },
                        onClick = { menuOpen = false; onStatusChange(ApplicationStatus.ACCEPTED) },
                    )
                    DropdownMenuItem(
                        text = { Text("Rechazar") },
                        onClick = { menuOpen = false; onStatusChange(ApplicationStatus.REJECTED) },
                    )
                }
            }
        }
    }
}
