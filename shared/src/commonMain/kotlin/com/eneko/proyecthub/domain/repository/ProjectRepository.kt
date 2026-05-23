package com.eneko.proyecthub.domain.repository

import com.eneko.proyecthub.domain.model.Project
import com.eneko.proyecthub.domain.model.ProjectStatus

/**
 * Acceso a `public.projects`.
 *
 * El RLS hace transparente que el feed del developer sólo devuelva proyectos
 * `validated`, el del admin todos, y el de la empresa sólo los suyos. Las
 * llamadas son las mismas; cambia el filtro que aplicamos en cliente
 * (Postgrest): `status=eq.validated` para el Dev, `status=eq.pending` para el
 * Admin.
 */
interface ProjectRepository {

    /** Feed para Developer: status `validated`, filtrable por skills/level/budget. */
    suspend fun getValidatedProjects(
        skills: List<String> = emptyList(),
        experienceLevel: String? = null,
        minBudget: Double? = null,
    ): List<Project>

    /** Feed para Admin: status `pending`. */
    suspend fun getPendingProjects(): List<Project>

    /** Cambia el estado de moderación (sólo Admin por RLS). */
    suspend fun updateStatus(projectId: Long, status: ProjectStatus): Project

    /** Inserta una oferta. La empresa fuerza `status = pending` antes de llamar. */
    suspend fun insert(project: Project): Project

    /**
     * Actualiza una oferta existente **sin** tocar el `status`. La
     * implementación filtra `status` del payload para preservar la moderación.
     */
    suspend fun updateContent(project: Project): Project

    suspend fun getByCompany(companyId: String): List<Project>

    suspend fun getById(id: Long): Project
}
