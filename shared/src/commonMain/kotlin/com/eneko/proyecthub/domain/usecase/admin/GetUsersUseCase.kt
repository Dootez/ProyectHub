package com.eneko.proyecthub.domain.usecase.admin

import com.eneko.proyecthub.domain.model.Profile
import com.eneko.proyecthub.domain.model.UserRole
import com.eneko.proyecthub.domain.repository.ProfileRepository

/** Listado paginado de usuarios para el panel del Admin. */
class GetUsersUseCase(private val repository: ProfileRepository) {

    suspend operator fun invoke(
        page: Int = 0,
        pageSize: Int = DEFAULT_PAGE_SIZE,
        role: UserRole? = null,
        newestFirst: Boolean = true,
    ): List<Profile> = repository.list(page, pageSize, role, newestFirst)

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }
}
