package com.eneko.proyecthub.domain.usecase.developer

import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.domain.model.DeveloperProfile
import com.eneko.proyecthub.domain.repository.DeveloperRepository

/** Actualiza el perfil del Developer autenticado con validaciones locales. */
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
        return repository.update(profile)
    }
}
