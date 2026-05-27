package com.eneko.proyecthub.presentation.developer.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eneko.proyecthub.domain.model.Certification
import com.eneko.proyecthub.domain.model.Education
import com.eneko.proyecthub.domain.model.ExperienceItem
import com.eneko.proyecthub.domain.model.InterestLink
import com.eneko.proyecthub.domain.model.Language
import com.eneko.proyecthub.domain.model.PortfolioProject

@Composable
fun DeveloperProfileScreen(viewModel: DeveloperProfileViewModel) {
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val profile = draft ?: return Text("Cargando perfil…", Modifier.padding(16.dp))

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionTitle("Datos básicos")
        OutlinedTextField(
            value = profile.firstName, onValueChange = viewModel::onFirstNameChange,
            label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = profile.lastName, onValueChange = viewModel::onLastNameChange,
            label = { Text("Apellidos") }, modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = profile.phone, onValueChange = viewModel::onPhoneChange,
            label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = profile.contactEmail, onValueChange = viewModel::onContactEmailChange,
            label = { Text("Email de contacto") }, modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = profile.avatarUrl.orEmpty(), onValueChange = viewModel::onAvatarUrlChange,
            label = { Text("URL del avatar (opcional)") }, modifier = Modifier.fillMaxWidth(),
        )

        Divider()
        SectionTitle("Experiencia")
        ExperienceSection(profile.experience, viewModel::addExperience, viewModel::removeExperience)

        Divider()
        SectionTitle("Formación")
        EducationSection(profile.education, viewModel::addEducation, viewModel::removeEducation)

        Divider()
        SectionTitle("Idiomas")
        LanguagesSection(profile.languages, viewModel::addLanguage, viewModel::removeLanguage)

        Divider()
        SectionTitle("Certificaciones")
        CertificationsSection(profile.certifications, viewModel::addCertification, viewModel::removeCertification)

        Divider()
        SectionTitle("Proyectos")
        ProjectsSection(profile.projects, viewModel::addProject, viewModel::removeProject)

        Divider()
        SectionTitle("Enlaces de interés")
        InterestLinksSection(profile.interestLinks, viewModel::addInterestLink, viewModel::removeInterestLink)

        Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
            Text("Guardar cambios")
        }
    }
}

// ---------- Composables auxiliares reutilizados por todas las secciones ----------

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun Divider() {
    HorizontalDivider(Modifier.padding(vertical = 8.dp))
}

/**
 * Fila de un item del CV: resumen + botón "Quitar". No hay edición — se
 * quita y se vuelve a añadir si hace falta. Trade-off consciente por
 * simplicidad de UI en este MVP.
 */
@Composable
private fun ItemRow(primary: String, secondary: String?, onRemove: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(primary, style = MaterialTheme.typography.bodyMedium)
                if (!secondary.isNullOrBlank()) {
                    Text(
                        text = secondary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            TextButton(onClick = onRemove) { Text("Quitar") }
        }
    }
}

@Composable
private fun FormActions(onCancel: () -> Unit, onConfirm: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Cancelar") }
        Button(onClick = onConfirm, modifier = Modifier.weight(1f)) { Text("Añadir") }
    }
}

// ---------- Experiencia ----------

@Composable
private fun ExperienceSection(
    items: List<ExperienceItem>,
    onAdd: (ExperienceItem) -> Unit,
    onRemove: (Int) -> Unit,
) {
    items.forEachIndexed { index, item ->
        ItemRow(
            primary = "${item.position} @ ${item.company}",
            secondary = listOfNotNull(item.period, item.description).joinToString(" — "),
            onRemove = { onRemove(index) },
        )
    }
    var showForm by remember { mutableStateOf(false) }
    if (showForm) {
        var company by remember { mutableStateOf("") }
        var position by remember { mutableStateOf("") }
        var period by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(company, { company = it }, label = { Text("Empresa") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(position, { position = it }, label = { Text("Puesto") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(period, { period = it }, label = { Text("Periodo (ej. 2022 - actualidad)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(description, { description = it }, label = { Text("Descripción") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            FormActions(
                onCancel = { showForm = false },
                onConfirm = {
                    if (company.isNotBlank() && position.isNotBlank()) {
                        onAdd(ExperienceItem(company, position, period.ifBlank { null }, description.ifBlank { null }))
                        showForm = false
                    }
                },
            )
        }
    } else {
        OutlinedButton(onClick = { showForm = true }, modifier = Modifier.fillMaxWidth()) {
            Text("+ Añadir experiencia")
        }
    }
}

// ---------- Formación ----------

@Composable
private fun EducationSection(
    items: List<Education>,
    onAdd: (Education) -> Unit,
    onRemove: (Int) -> Unit,
) {
    items.forEachIndexed { index, item ->
        ItemRow(
            primary = "${item.title} — ${item.institution}",
            secondary = item.year,
            onRemove = { onRemove(index) },
        )
    }
    var showForm by remember { mutableStateOf(false) }
    if (showForm) {
        var institution by remember { mutableStateOf("") }
        var title by remember { mutableStateOf("") }
        var year by remember { mutableStateOf("") }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(institution, { institution = it }, label = { Text("Centro / Universidad") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(title, { title = it }, label = { Text("Título") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(year, { year = it }, label = { Text("Año (opcional)") }, modifier = Modifier.fillMaxWidth())
            FormActions(
                onCancel = { showForm = false },
                onConfirm = {
                    if (institution.isNotBlank() && title.isNotBlank()) {
                        onAdd(Education(institution, title, year.ifBlank { null }))
                        showForm = false
                    }
                },
            )
        }
    } else {
        OutlinedButton(onClick = { showForm = true }, modifier = Modifier.fillMaxWidth()) {
            Text("+ Añadir formación")
        }
    }
}

// ---------- Idiomas ----------

@Composable
private fun LanguagesSection(
    items: List<Language>,
    onAdd: (Language) -> Unit,
    onRemove: (Int) -> Unit,
) {
    items.forEachIndexed { index, item ->
        ItemRow(primary = item.name, secondary = item.level, onRemove = { onRemove(index) })
    }
    var showForm by remember { mutableStateOf(false) }
    if (showForm) {
        var name by remember { mutableStateOf("") }
        var level by remember { mutableStateOf("") }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Idioma") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(level, { level = it }, label = { Text("Nivel (A1-C2 / nativo)") }, modifier = Modifier.fillMaxWidth())
            FormActions(
                onCancel = { showForm = false },
                onConfirm = {
                    if (name.isNotBlank() && level.isNotBlank()) {
                        onAdd(Language(name, level))
                        showForm = false
                    }
                },
            )
        }
    } else {
        OutlinedButton(onClick = { showForm = true }, modifier = Modifier.fillMaxWidth()) {
            Text("+ Añadir idioma")
        }
    }
}

// ---------- Certificaciones ----------

@Composable
private fun CertificationsSection(
    items: List<Certification>,
    onAdd: (Certification) -> Unit,
    onRemove: (Int) -> Unit,
) {
    items.forEachIndexed { index, item ->
        ItemRow(
            primary = item.name,
            secondary = listOfNotNull(item.issuer, item.year).joinToString(" · "),
            onRemove = { onRemove(index) },
        )
    }
    var showForm by remember { mutableStateOf(false) }
    if (showForm) {
        var name by remember { mutableStateOf("") }
        var issuer by remember { mutableStateOf("") }
        var year by remember { mutableStateOf("") }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Nombre de la certificación") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(issuer, { issuer = it }, label = { Text("Emisor (opcional)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(year, { year = it }, label = { Text("Año (opcional)") }, modifier = Modifier.fillMaxWidth())
            FormActions(
                onCancel = { showForm = false },
                onConfirm = {
                    if (name.isNotBlank()) {
                        onAdd(Certification(name, issuer.ifBlank { null }, year.ifBlank { null }))
                        showForm = false
                    }
                },
            )
        }
    } else {
        OutlinedButton(onClick = { showForm = true }, modifier = Modifier.fillMaxWidth()) {
            Text("+ Añadir certificación")
        }
    }
}

// ---------- Proyectos ----------

@Composable
private fun ProjectsSection(
    items: List<PortfolioProject>,
    onAdd: (PortfolioProject) -> Unit,
    onRemove: (Int) -> Unit,
) {
    items.forEachIndexed { index, item ->
        ItemRow(
            primary = item.name,
            secondary = listOfNotNull(item.description, item.url).joinToString(" — "),
            onRemove = { onRemove(index) },
        )
    }
    var showForm by remember { mutableStateOf(false) }
    if (showForm) {
        var name by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Nombre del proyecto") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(description, { description = it }, label = { Text("Descripción (opcional)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(url, { url = it }, label = { Text("URL (opcional)") }, modifier = Modifier.fillMaxWidth())
            FormActions(
                onCancel = { showForm = false },
                onConfirm = {
                    if (name.isNotBlank()) {
                        onAdd(PortfolioProject(name, description.ifBlank { null }, url.ifBlank { null }))
                        showForm = false
                    }
                },
            )
        }
    } else {
        OutlinedButton(onClick = { showForm = true }, modifier = Modifier.fillMaxWidth()) {
            Text("+ Añadir proyecto")
        }
    }
}

// ---------- Enlaces de interés ----------

@Composable
private fun InterestLinksSection(
    items: List<InterestLink>,
    onAdd: (InterestLink) -> Unit,
    onRemove: (Int) -> Unit,
) {
    items.forEachIndexed { index, item ->
        ItemRow(primary = item.label, secondary = item.url, onRemove = { onRemove(index) })
    }
    var showForm by remember { mutableStateOf(false) }
    if (showForm) {
        var label by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(label, { label = it }, label = { Text("Etiqueta (ej. GitHub)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(url, { url = it }, label = { Text("URL") }, modifier = Modifier.fillMaxWidth())
            FormActions(
                onCancel = { showForm = false },
                onConfirm = {
                    if (label.isNotBlank() && url.isNotBlank()) {
                        onAdd(InterestLink(label, url))
                        showForm = false
                    }
                },
            )
        }
    } else {
        OutlinedButton(onClick = { showForm = true }, modifier = Modifier.fillMaxWidth()) {
            Text("+ Añadir enlace")
        }
    }
}
