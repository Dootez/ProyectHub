package com.eneko.proyecthub.domain.usecase.auth

import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.domain.model.Session
import com.eneko.proyecthub.domain.repository.AuthRepository

/** Login con validación local mínima previa al envío. */
class SignInUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Session {
        if (email.isBlank() || password.isBlank()) {
            throw DomainException.Validation("Email y contraseña son obligatorios.")
        }
        return auth.signIn(email.trim(), password)
    }
}
