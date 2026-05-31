package com.eneko.proyecthub.data.repository

import com.eneko.proyecthub.core.network.SupabaseConfig
import com.eneko.proyecthub.core.network.runCatchingDomain
import com.eneko.proyecthub.data.remote.api.PostgrestApi
import com.eneko.proyecthub.data.remote.dto.ProfileBanDto
import com.eneko.proyecthub.data.remote.dto.ProfileDto
import com.eneko.proyecthub.data.remote.dto.toDomain
import com.eneko.proyecthub.domain.model.Profile
import com.eneko.proyecthub.domain.model.UserRole
import com.eneko.proyecthub.domain.repository.ProfileRepository
import io.ktor.client.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class ProfileRepositoryImpl(
    client: HttpClient,
    config: SupabaseConfig,
) : ProfileRepository, PostgrestApi(client, config, table = "profiles") {

    override suspend fun list(
        page: Int,
        pageSize: Int,
        role: UserRole?,
        newestFirst: Boolean,
    ): List<Profile> = withContext(Dispatchers.IO) {
        runCatchingDomain("la lista de perfiles") {
            val from = page.coerceAtLeast(0) * pageSize.coerceAtLeast(1)
            val to = from + pageSize - 1
            val filters = buildList {
                role?.let { add("role" to "eq.${it.raw}") }
            }
            selectMany<ProfileDto>(
                filters = filters,
                order = "created_at." + if (newestFirst) "desc" else "asc",
                rangeFrom = from,
                rangeTo = to,
            ).map { it.toDomain() }
        }
    }

    override suspend fun getById(id: String): Profile = withContext(Dispatchers.IO) {
        runCatchingDomain("el perfil $id") {
            selectSingle<ProfileDto>(filters = listOf("id" to "eq.$id")).toDomain()
        }
    }

    /**
     * Banea o desbanea un usuario.
     *
     * La RLS policy "Admin puede banear usuarios" (ver scripts SQL) restringe
     * este UPDATE a usuarios con rol `admin` en `profiles`. El PATCH fallará
     * con 406 si la política bloquea la operación — [updateOne] lo detecta y
     * lanza [com.eneko.proyecthub.core.result.DomainException.NotFound].
     */
    override suspend fun setBanned(userId: String, banned: Boolean) {
        withContext(Dispatchers.IO) {
            runCatchingDomain("el estado de baneo del usuario") {
                updateOne<ProfileDto>(
                    filters = listOf("id" to "eq.$userId"),
                    payload = ProfileBanDto(banned),
                )
            }
        }
    }
}
