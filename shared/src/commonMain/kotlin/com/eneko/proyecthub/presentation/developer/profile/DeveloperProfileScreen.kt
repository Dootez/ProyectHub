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
        OutlinedTextField(profile.firstName, viewModel::onFirstNameChange, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(profile.lastName, viewModel::onLastNameChange, label = { Text("Apellidos") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(profile.phone, viewModel::onPhoneChange, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(profile.contactEmail, viewModel::onContactEmailChange, label = { Text("Email de contacto") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(profile.avatarUrl.orEmpty(), viewModel::onAvatarUrlChange, label = { Text("URL del avatar (opcional)") }, modifier = Modifier.fillMaxWidth())

        Divider()
        SectionTitle("Experiencia")
        ExperienceSection(profile.experience, viewModel::addExperience, viewModel::updateExperience, viewModel::removeExperience)

        Divider()
        SectionTitle("Formación")
        EducationSection(profile.education, viewModel::addEducation, viewModel::updateEducation, viewModel::removeEducation)

        Divider()
        SectionTitle("Idiomas")
        LanguagesSection(profile.languages, viewModel::addLanguage, viewModel::updateLanguage, viewModel::removeLanguage)

        Divider()
        SectionTitle("Certificaciones")
        CertificationsSection(profile.certifications, viewModel::addCertification, viewModel::updateCertification, viewModel::removeCertification)

        Divider()
        SectionTitle("Proyectos")
        ProjectsSection(profile.projects, viewModel::addProject, viewModel::updateProject, viewModel::removeProject)

        Divider()
        SectionTitle("Enlaces de interés")
        InterestLinksSection(profile.interestLinks, viewModel::addInterestLink, viewModel::updateInterestLink, viewModel::removeInterestLink)

        Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
            Text("Guardar cambios")
        }
    }
}

// ---------- Estado interno de cada sección ----------

private sealed interface SectionMode {
    data object Idle : SectionMode
    data object Adding : SectionMode
    data class Editing(val index: Int) : SectionMode
}

// ---------- Composables auxiliares ----------

@Composable private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable private fun Divider() {
    HorizontalDivider(Modifier.padding(vertical = 8.dp))
}

@Composable
private fun ItemRow(primary: String, secondary: String?, onEdit: () -> Unit, onRemove: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(primary, style = MaterialTheme.typography.bodyMedium)
                if (!secondary.isNullOrBlank()) {
                    Text(secondary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            TextButton(onClick = onEdit) { Text("Editar") }
            TextButton(onClick = onRemove) { Text("Quitar") }
        }
    }
}

@Composable
private fun FormActions(onCancel: () -> Unit, onConfirm: () -> Unit, confirmLabel: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Cancelar") }
        Button(onClick = onConfirm, modifier = Modifier.weight(1f)) { Text(confirmLabel) }
    }
}

@Composable
private fun AddButton(label: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(label) }
}

// ---------- Experiencia ----------

@Composable
private fun ExperienceSection(
    items: List<ExperienceItem>,
    onAdd: (ExperienceItem) -> Unit,
    onUpdate: (Int, ExperienceItem) -> Unit,
    onRemove: (Int) -> Unit,
) {
    var mode: SectionMode by remember { mutableStateOf(SectionMode.Idle) }
    items.forEachIndexed { i, item ->
        ItemRow(
            primary = "${item.position} @ ${item.company}",
            secondary = listOfNotNull(item.period, item.description).joinToString(" — "),
            onEdit = { mode = SectionMode.Editing(i) },
            onRemove = {
                onRemove(i)
                if ((mode as? SectionMode.Editing)?.index == i) mode = SectionMode.Idle
            },
        )
    }
    if (mode is SectionMode.Idle) {
        AddButton("+ Añadir experiencia") { mode = SectionMode.Adding }
    } else {
        val initial = (mode as? SectionMode.Editing)?.index?.let { items.getOrNull(it) }
        var company by remember(mode) { mutableStateOf(initial?.company.orEmpty()) }
        var position by remember(mode) { mutableStateOf(initial?.position.orEmpty()) }
        var period by remember(mode) { mutableStateOf(initial?.period.orEmpty()) }
        var description by remember(mode) { mutableStateOf(initial?.description.orEmpty()) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(company, { company = it }, label = { Text("Empresa") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(position, { position = it }, label = { Text("Puesto") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(period, { period = it }, label = { Text("Periodo (ej. 2022 - actualidad)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(description, { description = it }, label = { Text("Descripción") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            FormActions(
                onCancel = { mode = SectionMode.Idle },
                confirmLabel = if (mode is SectionMode.Editing) "Guardar" else "Añadir",
                onConfirm = {
                    if (company.isNotBlank() && position.isNotBlank()) {
                        val item = ExperienceItem(company, position, period.ifBlank { null }, description.ifBlank { null })
                        when (val m = mode) {
                            is SectionMode.Editing -> onUpdate(m.index, item)
                            else -> onAdd(item)
                        }
                        mode = SectionMode.Idle
                    }
                },
            )
        }
    }
}

// ---------- Formación ----------

@Composable
private fun EducationSection(
    items: List<Education>,
    onAdd: (Education) -> Unit,
    onUpdate: (Int, Education) -> Unit,
    onRemove: (Int) -> Unit,
) {
    var mode: SectionMode by remember { mutableStateOf(SectionMode.Idle) }
    items.forEachIndexed { i, item ->
        ItemRow(
            primary = "${item.title} — ${item.institution}",
            secondary = item.year,
            onEdit = { mode = SectionMode.Editing(i) },
            onRemove = {
                onRemove(i)
                if ((mode as? SectionMode.Editing)?.index == i) mode = SectionMode.Idle
            },
        )
    }
    if (mode is SectionMode.Idle) {
        AddButton("+ Añadir formación") { mode = SectionMode.Adding }
    } else {
        val initial = (mode as? SectionMode.Editing)?.index?.let { items.getOrNull(it) }
        var institution by remember(mode) { mutableStateOf(initial?.institution.orEmpty()) }
        var title by remember(mode) { mutableStateOf(initial?.title.orEmpty()) }
        var year by remember(mode) { mutableStateOf(initial?.year.orEmpty()) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(institution, { institution = it }, label = { Text("Centro / Universidad") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(title, { title = it }, label = { Text("Título") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(year, { year = it }, label = { Text("Año (opcional)") }, modifier = Modifier.fillMaxWidth())
            FormActions(
                onCancel = { mode = SectionMode.Idle },
                confirmLabel = if (mode is SectionMode.Editing) "Guardar" else "Añadir",
                onConfirm = {
                    if (institution.isNotBlank() && title.isNotBlank()) {
                        val item = Education(institution, title, year.ifBlank { null })
                        when (val m = mode) {
                            is SectionMode.Editing -> onUpdate(m.index, item)
                            else -> onAdd(item)
                        }
                        mode = SectionMode.Idle
                    }
                },
            )
        }
    }
}

// ---------- Idiomas ----------

@Composable
private fun LanguagesSection(
    items: List<Language>,
    onAdd: (Language) -> Unit,
    onUpdate: (Int, Language) -> Unit,
    onRemove: (Int) -> Unit,
) {
    var mode: SectionMode by remember { mutableStateOf(SectionMode.Idle) }
    items.forEachIndexed { i, item ->
        ItemRow(
            primary = item.name,
            secondary = item.level,
            onEdit = { mode = SectionMode.Editing(i) },
            onRemove = {
                onRemove(i)
                if ((mode as? SectionMode.Editing)?.index == i) mode = SectionMode.Idle
            },
        )
    }
    if (mode is SectionMode.Idle) {
        AddButton("+ Añadir idioma") { mode = SectionMode.Adding }
    } else {
        val initial = (mode as? SectionMode.Editing)?.index?.let { items.getOrNull(it) }
        var name by remember(mode) { mutableStateOf(initial?.name.orEmpty()) }
        var level by remember(mode) { mutableStateOf(initial?.level.orEmpty()) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Idioma") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(level, { level = it }, label = { Text("Nivel (A1-C2 / nativo)") }, modifier = Modifier.fillMaxWidth())
            FormActions(
                onCancel = { mode = SectionMode.Idle },
                confirmLabel = if (mode is SectionMode.Editing) "Guardar" else "Añadir",
                onConfirm = {
                    if (name.isNotBlank() && level.isNotBlank()) {
                        val item = Language(name, level)
                        when (val m = mode) {
                            is SectionMode.Editing -> onUpdate(m.index, item)
                            else -> onAdd(item)
                        }
                        mode = SectionMode.Idle
                    }
                },
            )
        }
    }
}

// ---------- Certificaciones ----------

@Composable
private fun CertificationsSection(
    items: List<Certification>,
    onAdd: (Certification) -> Unit,
    onUpdate: (Int, Certification) -> Unit,
    onRemove: (Int) -> Unit,
) {
    var mode: SectionMode by remember { mutableStateOf(SectionMode.Idle) }
    items.forEachIndexed { i, item ->
        ItemRow(
            primary = item.name,
            secondary = listOfNotNull(item.issuer, item.year).joinToString(" · "),
            onEdit = { mode = SectionMode.Editing(i) },
            onRemove = {
                onRemove(i)
                if ((mode as? SectionMode.Editing)?.index == i) mode = SectionMode.Idle
            },
        )
    }
    if (mode is SectionMode.Idle) {
        AddButton("+ Añadir certificación") { mode = SectionMode.Adding }
    } else {
        val initial = (mode as? SectionMode.Editing)?.index?.let { items.getOrNull(it) }
        var name by remember(mode) { mutableStateOf(initial?.name.orEmpty()) }
        var issuer by remember(mode) { mutableStateOf(initial?.issuer.orEmpty()) }
        var year by remember(mode) { mutableStateOf(initial?.year.orEmpty()) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Nombre de la certificación") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(issuer, { issuer = it }, label = { Text("Emisor (opcional)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(year, { year = it }, label = { Text("Año (opcional)") }, modifier = Modifier.fillMaxWidth())
            FormActions(
                onCancel = { mode = SectionMode.Idle },
                confirmLabel = if (mode is SectionMode.Editing) "Guardar" else "Añadir",
                onConfirm = {
                    if (name.isNotBlank()) {
                        val item = Certification(name, issuer.ifBlank { null }, year.ifBlank { null })
                        when (val m = mode) {
                            is SectionMode.Editing -> onUpdate(m.index, item)
                            else -> onAdd(item)
                        }
                        mode = SectionMode.Idle
                    }
                },
            )
        }
    }
}

// ---------- Proyectos ----------

@Composable
private fun ProjectsSection(
    items: List<PortfolioProject>,
    onAdd: (PortfolioProject) -> Unit,
    onUpdate: (Int, PortfolioProject) -> Unit,
    onRemove: (Int) -> Unit,
) {
    var mode: SectionMode by remember { mutableStateOf(SectionMode.Idle) }
    items.forEachIndexed { i, item ->
        ItemRow(
            primary = item.name,
            secondary = listOfNotNull(item.description, item.url).joinToString(" — "),
            onEdit = { mode = SectionMode.Editing(i) },
            onRemove = {
                onRemove(i)
                if ((mode as? SectionMode.Editing)?.index == i) mode = SectionMode.Idle
            },
        )
    }
    if (mode is SectionMode.Idle) {
        AddButton("+ Añadir proyecto") { mode = SectionMode.Adding }
    } else {
        val initial = (mode as? SectionMode.Editing)?.index?.let { items.getOrNull(it) }
        var name by remember(mode) { mutableStateOf(initial?.name.orEmpty()) }
        var description by remember(mode) { mutableStateOf(initial?.description.orEmpty()) }
        var url by remember(mode) { mutableStateOf(initial?.url.orEmpty()) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text("Nombre del proyecto") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(description, { description = it }, label = { Text("Descripción (opcional)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(url, { url = it }, label = { Text("URL (opcional, https://…)") }, modifier = Modifier.fillMaxWidth())
            FormActions(
                onCancel = { mode = SectionMode.Idle },
                confirmLabel = if (mode is SectionMode.Editing) "Guardar" else "Añadir",
                onConfirm = {
                    if (name.isNotBlank()) {
                        val item = PortfolioProject(name, description.ifBlank { null }, url.ifBlank { null })
                        when (val m = mode) {
                            is SectionMode.Editing -> onUpdate(m.index, item)
                            else -> onAdd(item)
                        }
                        mode = SectionMode.Idle
                    }
                },
            )
        }
    }
}

// ---------- Enlaces de interés ----------

@Composable
private fun InterestLinksSection(
    items: List<InterestLink>,
    onAdd: (InterestLink) -> Unit,
    onUpdate: (Int, InterestLink) -> Unit,
    onRemove: (Int) -> Unit,
) {
    var mode: SectionMode by remember { mutableStateOf(SectionMode.Idle) }
    items.forEachIndexed { i, item ->
        ItemRow(
            primary = item.label,
            secondary = item.url,
            onEdit = { mode = SectionMode.Editing(i) },
            onRemove = {
                onRemove(i)
                if ((mode as? SectionMode.Editing)?.index == i) mode = SectionMode.Idle
            },
        )
    }
    if (mode is SectionMode.Idle) {
        AddButton("+ Añadir enlace") { mode = SectionMode.Adding }
    } else {
        val initial = (mode as? SectionMode.Editing)?.index?.let { items.getOrNull(it) }
        var label by remember(mode) { mutableStateOf(initial?.label.orEmpty()) }
        var url by remember(mode) { mutableStateOf(initial?.url.orEmpty()) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(label, { label = it }, label = { Text("Etiqueta (ej. GitHub)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(url, { url = it }, label = { Text("URL (https://…)") }, modifier = Modifier.fillMaxWidth())
            FormActions(
                onCancel = { mode = SectionMode.Idle },
                confirmLabel = if (mode is SectionMode.Editing) "Guardar" else "Añadir",
                onConfirm = {
                    if (label.isNotBlank() && url.isNotBlank()) {
                        val item = InterestLink(label, url)
                        when (val m = mode) {
                            is SectionMode.Editing -> onUpdate(m.index, item)
                            else -> onAdd(item)
                        }
                        mode = SectionMode.Idle
                    }
                },
            )
        }
    }
}
