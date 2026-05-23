package com.eneko.proyecthub.presentation.auth.signup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Session
import com.eneko.proyecthub.domain.model.UserRole

@Composable
fun SignUpScreen(
    viewModel: SignUpViewModel,
    onRegistered: (Session) -> Unit,
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state) {
        (state as? UiState.Success<Session>)?.data?.let(onRegistered)
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Crear cuenta", style = MaterialTheme.typography.headlineSmall)

        Text("Soy una…", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = form.role == UserRole.DEVELOPER,
                onClick = { viewModel.update { it.copy(role = UserRole.DEVELOPER) } },
                label = { Text("Persona Dev") },
            )
            FilterChip(
                selected = form.role == UserRole.COMPANY,
                onClick = { viewModel.update { it.copy(role = UserRole.COMPANY) } },
                label = { Text("Empresa") },
            )
        }

        OutlinedTextField(
            value = form.email,
            onValueChange = { v -> viewModel.update { it.copy(email = v) } },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = form.password,
            onValueChange = { v -> viewModel.update { it.copy(password = v) } },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )

        when (form.role) {
            UserRole.DEVELOPER -> {
                OutlinedTextField(
                    value = form.firstName,
                    onValueChange = { v -> viewModel.update { it.copy(firstName = v) } },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = form.lastName,
                    onValueChange = { v -> viewModel.update { it.copy(lastName = v) } },
                    label = { Text("Apellidos") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = form.phone,
                    onValueChange = { v -> viewModel.update { it.copy(phone = v) } },
                    label = { Text("Teléfono") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            UserRole.COMPANY -> {
                OutlinedTextField(
                    value = form.companyName,
                    onValueChange = { v -> viewModel.update { it.copy(companyName = v) } },
                    label = { Text("Nombre de la empresa") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = form.cif,
                    onValueChange = { v -> viewModel.update { it.copy(cif = v) } },
                    label = { Text("CIF") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = form.sector,
                    onValueChange = { v -> viewModel.update { it.copy(sector = v) } },
                    label = { Text("Sector") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = form.employees,
                    onValueChange = { v -> viewModel.update { it.copy(employees = v.filter { it.isDigit() }) } },
                    label = { Text("Nº empleados") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            else -> Unit
        }

        Button(
            onClick = viewModel::submit,
            enabled = state !is UiState.Loading,
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (state is UiState.Loading) "Creando…" else "Crear cuenta") }

        (state as? UiState.Error)?.let { Text(it.message, color = MaterialTheme.colorScheme.error) }
    }
}
