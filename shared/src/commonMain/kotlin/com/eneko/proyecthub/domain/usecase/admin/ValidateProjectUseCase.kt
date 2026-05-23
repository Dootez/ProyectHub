package com.eneko.proyecthub.domain.usecase.admin

import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.model.ProjectStatus
import com.eneko.proyecthub.domain.repository.ProjectRepository

/**
 * Decisión de moderación: aprueba (`VALIDATED`) o rechaza (`REJECTED`) una
 * oferta. Cualquier otro destino se rechaza con [DomainException.Validation].
 */
class ValidateProjectUseCase(private val repository: ProjectRepository) {
    suspend operator fun invoke(projectId: Long, decision: ProjectStatus): Project {
        if (decision != ProjectStatus.VALIDATED && decision != ProjectStatus.REJECTED) {
            throw DomainException.Validation(
                "Sólo se permite VALIDATED o REJECTED, recibido $decision."
            )
        }
        return repository.updateStatus(projectId, decision)
    }
}
