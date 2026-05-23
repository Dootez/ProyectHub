package com.eneko.proyecthub.presentation.developer.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun DeveloperProfileScreen(viewModel: DeveloperProfileViewModel) {
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val profile = draft ?: return Text("Cargando perfil…", Modifier.padding(16.dp))

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = profile.firstName,
            onValueChange = viewModel::onFirstNameChange,
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = profile.lastName,
            onValueChange = viewModel::onLastNameChange,
            label = { Text("Apellidos") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = profile.phone,
            onValueChange = viewModel::onPhoneChange,
            label = { Text("Teléfono") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = profile.contactEmail,
            onValueChange = viewModel::onContactEmailChange,
            label = { Text("Email de contacto") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = profile.avatarUrl.orEmpty(),
            onValueChange = viewModel::onAvatarUrlChange,
            label = { Text("URL del avatar (opcional)") },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "Tu CV (formaciones, experiencia, idiomas…) se gestiona desde la pestaña de CV.",
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
        )
        Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth()) {
            Text("Guardar cambios")
        }
    }
}
