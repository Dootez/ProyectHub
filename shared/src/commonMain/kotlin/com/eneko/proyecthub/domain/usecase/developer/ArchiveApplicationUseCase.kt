package com.eneko.proyecthub.domain.usecase.developer

import com.eneko.proyecthub.domain.repository.ApplicationRepository

/**
 * Archiva o desarchiva una postulación del developer.
 *
 * La fila permanece en BBDD; simplemente cambia el flag `archived`. El feed de
 * postulaciones activas la oculta automáticamente cuando `archived = true`.
 */
class ArchiveApplicationUseCase(private val repository: ApplicationRepository) {
    suspend operator fun invoke(applicationId: Long, archived: Boolean) =
        repository.setArchived(applicationId, archived)
}
