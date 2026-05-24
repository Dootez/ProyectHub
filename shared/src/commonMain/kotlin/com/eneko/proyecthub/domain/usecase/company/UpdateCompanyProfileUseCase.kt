package com.eneko.proyecthub.domain.usecase.company

import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.domain.model.CompanyProfile
import com.eneko.proyecthub.domain.repository.CompanyRepository

/**
 * Actualiza el perfil de la empresa con validaciones locales antes de salir
 * a la red. El RLS de `companies` exige `auth.uid() = id`, así que un intento
 * de actualizar otra empresa termina en 403 → `DomainException.Authentication`.
 */
class UpdateCompanyProfileUseCase(private val repository: CompanyRepository) {

    suspend operator fun invoke(profile: CompanyProfile): CompanyProfile {
        if (profile.companyName.isBlank()) {
            throw DomainException.Validation("El nombre de la empresa es obligatorio.")
        }
        if (profile.cif.isBlank()) {
            throw DomainException.Validation("El CIF es obligatorio.")
        }
        if (profile.sector.isBlank()) {
            throw DomainException.Validation("El sector es obligatorio.")
        }
        if (profile.employeeCount < 1) {
            throw DomainException.Validation(
                "El número de empleados debe ser al menos 1 (constraint en BBDD)."
            )
        }
        return repository.update(profile)
    }
}
