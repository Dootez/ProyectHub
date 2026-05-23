package com.eneko.proyecthub.domain.model

/**
 * Sesión activa: JWT y datos mínimos del usuario autenticado.
 *
 * El `accessToken` se inyecta en cada petición a Supabase como `Authorization:
 * Bearer …`. `refreshToken` se almacena para renovar antes de la expiración.
 */
data class Session(
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Long,        // epoch seconds
    val userId: String,
    val email: String,
    val role: UserRole,
)
