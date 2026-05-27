package com.eneko.proyecthub.presentation.company.publish

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eneko.proyecthub.core.result.UiState
import compose.icons.FeatherIcons
import compose.icons.feathericons.X

@Composable
fun PublishProjectScreen(viewModel: PublishProjectViewModel) {
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = viewModel::save) {
                Text(if (state is UiState.Loading) "Guardando…" else "Publicar")
            }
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

            Text("Tecnologías", style = MaterialTheme.typography.labelLarge)
            TechStackEditor(
                items = draft.techStack,
                onChange = viewModel::onTechStackChange,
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

/**
 * Editor de etiquetas tipo "chip". El usuario escribe una tecnología, pulsa
 * Enter (acción IME "Done") y la tag se materializa como [InputChip]; el
 * input se limpia para escribir la siguiente. Click sobre la chip → la
 * elimina.
 *
 * - Trim + dedup case-insensitive: "Kotlin" y "kotlin" cuentan como la
 *   misma, evita dobles en la query `tech_stack=cs.{...}` de PostgREST.
 * - Vacío después de trim → no se añade nada (Enter en blanco no rompe nada).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TechStackEditor(
    items: List<String>,
    onChange: (List<String>) -> Unit,
) {
    var input by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (items.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items.forEachIndexed { index, tech ->
                    InputChip(
                        selected = false,
                        onClick = { onChange(items.toMutableList().also { it.removeAt(index) }) },
                        label = { Text(tech) },
                        trailingIcon = {
                            Icon(
                                imageVector = FeatherIcons.X,
                                contentDescription = "Quitar $tech",
                                modifier = Modifier.size(14.dp),
                            )
                        },
                    )
                }
            }
        }
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Escribe una tecnología y pulsa Enter") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    val candidate = input.trim()
                    if (candidate.isNotEmpty() &&
                        items.none { it.equals(candidate, ignoreCase = true) }
                    ) {
                        onChange(items + candidate)
                    }
                    input = ""
                },
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
