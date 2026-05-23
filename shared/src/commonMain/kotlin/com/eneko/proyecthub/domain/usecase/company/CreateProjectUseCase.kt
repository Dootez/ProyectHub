package com.eneko.proyecthub.domain.usecase.company

import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.model.ProjectStatus
import com.eneko.proyecthub.domain.repository.ProjectRepository

/**
 * Publica una nueva oferta. Independientemente del valor del draft, el `status`
 * se fuerza a [ProjectStatus.PENDING] para preservar la moderación.
 *
 * El RLS exige `company_id = auth.uid()`. Cualquier intento de publicar en
 * nombre de otra empresa termina en 403 → [DomainException.Authentication].
 */
class CreateProjectUseCase(private val repository: ProjectRepository) {

    suspend operator fun invoke(draft: Project): Project {
        if (draft.title.isBlank()) throw DomainException.Validation("El título es obligatorio.")
        if (draft.budget <= 0.0) {
            throw DomainException.Validation("El presupuesto debe ser positivo (constraint en BBDD).")
        }
        if (draft.techStack.isEmpty()) {
            throw DomainException.Validation("Debes indicar al menos una tecnología.")
        }
        return repository.insert(draft.copy(status = ProjectStatus.PENDING))
    }
}
