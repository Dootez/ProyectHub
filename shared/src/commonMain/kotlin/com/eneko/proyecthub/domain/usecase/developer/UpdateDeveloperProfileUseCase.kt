package com.eneko.proyecthub.domain.usecase.developer

import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.domain.model.DeveloperProfile
import com.eneko.proyecthub.domain.repository.DeveloperRepository

/**
 * Actualiza el perfil del Developer autenticado con validaciones locales.
 *
 * Más allá de los campos básicos (nombre, apellidos, teléfono, email de
 * contacto), comprueba que todas las URLs presentes en los enlaces de
 * interés y en los proyectos del portfolio son sintácticamente válidas.
 * No queremos enviar `linkedin.com/in/ada` (sin esquema) al servidor para
 * que después la UI de la empresa no consiga abrirlas con Intent.
 */
class UpdateDeveloperProfileUseCase(private val repository: DeveloperRepository) {

    suspend operator fun invoke(profile: DeveloperProfile): DeveloperProfile {
        if (profile.firstName.isBlank() || profile.lastName.isBlank()) {
            throw DomainException.Validation("Nombre y apellidos son obligatorios.")
        }
        if (profile.phone.isBlank()) {
            throw DomainException.Validation("El teléfono es obligatorio (constraint NOT NULL en BBDD).")
        }
        if (!profile.contactEmail.contains('@')) {
            throw DomainException.Validation("Email de contacto no válido.")
        }
        profile.interestLinks.forEachIndexed { index, link ->
            if (!isProbablyHttpUrl(link.url)) {
                throw DomainException.Validation(
                    "Enlace ${index + 1} (\"${link.label}\"): la URL '${link.url}' debe empezar por http:// o https://."
                )
            }
        }
        profile.projects.forEach { project ->
            val url = project.url
            if (!url.isNullOrBlank() && !isProbablyHttpUrl(url)) {
                throw DomainException.Validation(
                    "Proyecto \"${project.name}\": la URL '$url' debe empezar por http:// o https://."
                )
            }
        }
        return repository.update(profile)
    }

    /**
     * Validador deliberadamente laxo: comprueba prefijo + que haya algo después
     * de `://`. No usamos regex porque las URLs reales tienen demasiados casos
     * borde. La validación estricta queda en el lado servidor / al hacer click.
     */
    private fun isProbablyHttpUrl(value: String): Boolean {
        val trimmed = value.trim()
        return (trimmed.startsWith("https://") || trimmed.startsWith("http://")) &&
            trimmed.substringAfter("://").isNotBlank()
    }
}
