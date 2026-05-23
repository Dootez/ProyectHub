package com.eneko.proyecthub.domain.usecase.company

import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.domain.model.Application
import com.eneko.proyecthub.domain.model.ApplicationStatus
import com.eneko.proyecthub.domain.repository.ApplicationRepository

/**
 * Cambia el estado de una postulación al destino elegido en el Dropdown.
 *
 * Sólo se permiten transiciones a [ApplicationStatus.IN_PROGRESS],
 * [ApplicationStatus.ACCEPTED] o [ApplicationStatus.REJECTED]; `unread`/`read`
 * los maneja [ViewCandidateProfileUseCase] y `withdrawn` lo dispara el
 * propio Developer, no la empresa.
 */
class UpdateApplicationStatusUseCase(private val repository: ApplicationRepository) {

    suspend operator fun invoke(applicationId: Long, target: ApplicationStatus): Application {
        if (target !in ALLOWED) {
            throw DomainException.Validation(
                "La empresa sólo puede mover el candidato a in_progress, accepted o rejected."
            )
        }
        return repository.updateStatus(applicationId, target)
    }

    private companion object {
        val ALLOWED = setOf(
            ApplicationStatus.IN_PROGRESS,
            ApplicationStatus.ACCEPTED,
            ApplicationStatus.REJECTED,
        )
    }
}
