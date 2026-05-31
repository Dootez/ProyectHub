package com.eneko.proyecthub.domain.usecase.admin

import com.eneko.proyecthub.domain.repository.ProfileRepository

/**
 * Banea o desbanea un usuario de la plataforma.
 *
 * Cuando [banned] = true, el usuario seguirá existiendo en BBDD pero no podrá
 * iniciar sesión: [com.eneko.proyecthub.data.repository.AuthRepositoryImpl]
 * detecta el flag y lanza [com.eneko.proyecthub.core.result.DomainException.Authentication]
 * con el mensaje "Has sido baneado de la plataforma."
 *
 * Solo el admin puede ejecutar esta acción (la BBDD lo verifica vía RLS).
 */
class BanUserUseCase(private val profiles: ProfileRepository) {
    suspend operator fun invoke(userId: String, banned: Boolean) =
        profiles.setBanned(userId, banned)
}
