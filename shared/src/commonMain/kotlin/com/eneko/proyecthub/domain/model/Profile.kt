package com.eneko.proyecthub.domain.model

/** Fila de `public.profiles`. Identidad mínima común a los tres roles. */
data class Profile(
    val id: String,           // UUID de auth.users
    val role: UserRole,
    val email: String,
)
