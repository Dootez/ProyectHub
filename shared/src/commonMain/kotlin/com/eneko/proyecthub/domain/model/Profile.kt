package com.eneko.proyecthub.domain.model

/**
 * Fila de `public.profiles`. Identidad mínima común a los tres roles.
 *
 * [banned] = true cuando el admin ha bloqueado el acceso de este usuario.
 * El login lo detecta antes de activar la sesión y muestra el mensaje adecuado.
 */
data class Profile(
    val id: String,           // UUID de auth.users
    val role: UserRole,
    val email: String,
    val banned: Boolean = false,
)
