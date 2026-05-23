package com.eneko.proyecthub.domain.model

/**
 * Rol del usuario en la plataforma. Mapeo 1:1 con el enum `user_role` de
 * Postgres (`'developer' | 'company' | 'admin'`).
 */
enum class UserRole(val raw: String) {
    DEVELOPER("developer"),
    COMPANY("company"),
    ADMIN("admin");

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.raw == raw } ?: DEVELOPER
    }
}
