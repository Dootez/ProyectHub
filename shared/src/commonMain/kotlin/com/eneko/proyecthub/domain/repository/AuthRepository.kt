package com.eneko.proyecthub.domain.repository

import com.eneko.proyecthub.domain.model.Session
import com.eneko.proyecthub.domain.model.UserRole
import kotlinx.coroutines.flow.StateFlow

/**
 * Autenticación contra `auth.users` (GoTrue de Supabase).
 *
 * La implementación mantiene un [StateFlow] con la sesión actual: las pantallas
 * pueden observarlo para navegar entre login y la app autenticada.
 */
interface AuthRepository {

    val session: StateFlow<Session?>

    /** Login con email/contraseña. Persiste la sesión y la emite por [session]. */
    suspend fun signIn(email: String, password: String): Session

    /**
     * Alta de usuario. El trigger `handle_new_user` crea las filas en
     * `profiles` + `developers`/`companies` a partir de `raw_user_meta_data`.
     */
    suspend fun signUp(
        email: String,
        password: String,
        role: UserRole,
        metadata: Map<String, String> = emptyMap(),
    ): Session

    /** Invalida el JWT en GoTrue y borra la sesión local. */
    suspend fun signOut()
}
