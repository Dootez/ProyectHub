package com.eneko.proyecthub.presentation.company.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.core.screen.Screen
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.presentation.navigation.LocalAppGraph
import com.eneko.proyecthub.presentation.navigation.LocalSession

@Composable
fun CompanyProfileScreen(viewModel: CompanyProfileViewModel) {
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val profile = draft ?: return Text("Cargando perfil…", Modifier.padding(16.dp))

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = profile.companyName,
            onValueChange = viewModel::onNameChange,
            label = { Text("Nombre de la empresa") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = profile.cif,
            onValueChange = viewModel::onCifChange,
            label = { Text("CIF") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = profile.sector,
            onValueChange = viewModel::onSectorChange,
            label = { Text("Sector") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = profile.employeeCount.toString(),
            onValueChange = { input ->
                viewModel.onEmployeeCountChange(input.filter { it.isDigit() }.toIntOrNull() ?: 1)
            },
            label = { Text("Nº de empleados") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = viewModel::save,
            enabled = state !is UiState.Loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state is UiState.Loading) "Guardando…" else "Guardar cambios")
        }
        (state as? UiState.Error)?.let {
            Text(it.message, color = MaterialTheme.colorScheme.error)
        }
    }
}

/** Voyager [Screen] del tab "Mi empresa". No tiene drill-down. */
data object CompanyProfileRoute : Screen {
    @Composable
    override fun Content() {
        val graph = LocalAppGraph.current
        val session = LocalSession.current
        val vm = androidx.compose.runtime.remember(graph, session.userId) {
            CompanyProfileViewModel(
                companyId = session.userId,
                repository = graph.companyRepository,
                updateProfile = graph.updateCompanyProfile,
            )
        }
        CompanyProfileScreen(viewModel = vm)
    }
}
