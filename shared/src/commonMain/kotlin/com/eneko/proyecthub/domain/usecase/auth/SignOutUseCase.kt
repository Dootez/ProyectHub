package com.eneko.proyecthub.domain.usecase.auth

import com.eneko.proyecthub.domain.repository.AuthRepository

class SignOutUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke() = auth.signOut()
}
