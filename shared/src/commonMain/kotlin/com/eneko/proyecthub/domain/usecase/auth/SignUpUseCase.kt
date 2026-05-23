package com.eneko.proyecthub.domain.usecase.auth

import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.domain.model.Session
import com.eneko.proyecthub.domain.model.UserRole
import com.eneko.proyecthub.domain.repository.AuthRepository

/**
 * Alta de usuario. El metadata (`first_name`, `last_name`, `phone`,
 * `company_name`, `cif`, `sector`, `employee_count`) se envía como
 * `raw_user_meta_data`. El trigger `handle_new_user` lo lee y crea la fila
 * correspondiente en `developers` o `companies`.
 */
class SignUpUseCase(private val auth: AuthRepository) {

    suspend operator fun invoke(
        email: String,
        password: String,
        role: UserRole,
        metadata: Map<String, String> = emptyMap(),
    ): Session {
        if (email.isBlank() || !email.contains('@')) {
            throw DomainException.Validation("Email no válido.")
        }
        if (password.length < 6) {
            throw DomainException.Validation("La contraseña debe tener al menos 6 caracteres.")
        }
        if (role == UserRole.ADMIN) {
            throw DomainException.Validation("El rol de administrador no se crea desde la app.")
        }
        return auth.signUp(email.trim(), password, role, metadata)
    }
}
