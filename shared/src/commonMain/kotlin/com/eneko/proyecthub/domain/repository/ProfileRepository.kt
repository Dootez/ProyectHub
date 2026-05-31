package com.eneko.proyecthub.domain.repository

import com.eneko.proyecthub.domain.model.Profile
import com.eneko.proyecthub.domain.model.UserRole

/**
 * Acceso a `public.profiles`. Sólo lectura desde el cliente; las altas las
 * realiza el trigger `handle_new_user`.
 */
interface ProfileRepository {

    /** Listado paginado para el flujo Admin. Filtra opcionalmente por rol. */
    suspend fun list(
        page: Int,
        pageSize: Int,
        role: UserRole? = null,
        newestFirst: Boolean = true,
    ): List<Profile>

    suspend fun getById(id: String): Profile

    /**
     * Banea o desbanea un usuario por su id.
     * Solo el admin puede ejecutar esta operación (controlado por RLS en BBDD).
     */
    suspend fun setBanned(userId: String, banned: Boolean)
}
