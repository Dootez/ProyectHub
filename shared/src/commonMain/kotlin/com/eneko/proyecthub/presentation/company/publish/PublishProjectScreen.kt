package com.eneko.proyecthub.presentation.company.publish

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eneko.proyecthub.core.result.UiState

@Composable
fun PublishProjectScreen(viewModel: PublishProjectViewModel) {
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::save,
                icon = { Icon(Icons.Outlined.Save, contentDescription = null) },
                text = { Text(if (state is UiState.Loading) "Guardando…" else "Publicar") },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = draft.title,
                onValueChange = viewModel::onTitleChange,
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = draft.description,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text("Descripción") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = draft.budget.toString(),
                onValueChange = { viewModel.onBudgetChange(it.toDoubleOrNull() ?: 0.0) },
                label = { Text("Presupuesto (€)") },
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Nivel de experiencia", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("junior", "mid", "senior").forEach { level ->
                    FilterChip(
                        selected = draft.experienceLevel == level,
                        onClick = { viewModel.onLevelChange(level) },
                        label = { Text(level.replaceFirstChar { it.titlecase() }) },
                    )
                }
            }
            OutlinedTextField(
                value = draft.techStack.joinToString(", "),
                onValueChange = { input ->
                    viewModel.onTechStackChange(
                        input.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    )
                },
                label = { Text("Tecnologías (separadas por comas)") },
                modifier = Modifier.fillMaxWidth(),
            )
            when (val s = state) {
                is UiState.Error -> Text(s.message, color = MaterialTheme.colorScheme.error)
                is UiState.Success -> Text(
                    text = "Oferta guardada correctamente.",
                    color = MaterialTheme.colorScheme.primary,
                )
                else -> Unit
            }
        }
    }
}
