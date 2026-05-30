package com.eneko.proyecthub.domain.repository

import com.eneko.proyecthub.domain.model.Application
import com.eneko.proyecthub.domain.model.ApplicationStatus

/**
 * Operaciones sobre `public.applications`.
 *
 * **Importante**: no existe la RPC `mark_application_as_read` en el esquema
 * actual. La transición `unread → read` se hace con un `UPDATE` directo sobre
 * la fila identificada por `(project_id, developer_id)` — la combinación es
 * única por el constraint `unique_developer_project_application`.
 */
interface ApplicationRepository {

    /**
     * Postulaciones activas del developer (archived = false).
     * Usar [getArchivedByDeveloper] para las archivadas.
     */
    suspend fun getByDeveloper(developerId: String): List<Application>

    /** Postulaciones archivadas del developer (archived = true). */
    suspend fun getArchivedByDeveloper(developerId: String): List<Application>

    suspend fun getByProject(projectId: Long): List<Application>

    /** Inserta una postulación. Estado inicial fijado por DEFAULT en BBDD: `unread`. */
    suspend fun apply(projectId: Long, developerId: String): Application

    /** UPDATE atómico de la fila a `read`. Idempotente. */
    suspend fun markAsRead(projectId: Long, developerId: String)

    /** Cambia el estado por id de aplicación (vista de empresa). */
    suspend fun updateStatus(applicationId: Long, status: ApplicationStatus): Application

    /** Archiva o desarchiva una postulación por id. */
    suspend fun setArchived(applicationId: Long, archived: Boolean)
}
