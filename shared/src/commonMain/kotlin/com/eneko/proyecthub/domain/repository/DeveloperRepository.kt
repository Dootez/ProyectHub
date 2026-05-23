package com.eneko.proyecthub.domain.repository

import com.eneko.proyecthub.domain.model.DeveloperProfile

/** CRUD del perfil completo del developer (datos + CV en JSONB). */
interface DeveloperRepository {

    suspend fun getById(id: String): DeveloperProfile

    /**
     * Actualiza el perfil del developer autenticado. El RLS sólo permite
     * actualizar la propia fila (`auth.uid() = id`), así que llamadas con
     * `id` ajeno fallarán con 403 → [com.eneko.proyecthub.core.result.DomainException.Authentication].
     */
    suspend fun update(profile: DeveloperProfile): DeveloperProfile
}
