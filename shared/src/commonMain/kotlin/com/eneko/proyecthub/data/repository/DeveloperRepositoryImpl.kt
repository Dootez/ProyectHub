package com.eneko.proyecthub.data.repository

import com.eneko.proyecthub.core.network.SupabaseConfig
import com.eneko.proyecthub.core.network.runCatchingDomain
import com.eneko.proyecthub.data.remote.api.PostgrestApi
import com.eneko.proyecthub.data.remote.dto.DeveloperDto
import com.eneko.proyecthub.data.remote.dto.toDomain
import com.eneko.proyecthub.data.remote.dto.toUpdateDto
import com.eneko.proyecthub.domain.model.DeveloperProfile
import com.eneko.proyecthub.domain.repository.DeveloperRepository
import io.ktor.client.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Lectura del developer con embed PostgREST (`select=*,profiles(email)`) para
 * traer el email del perfil base en la misma petición.
 */
internal class DeveloperRepositoryImpl(
    client: HttpClient,
    config: SupabaseConfig,
) : DeveloperRepository, PostgrestApi(client, config, table = "developers") {

    override suspend fun getById(id: String): DeveloperProfile = withContext(Dispatchers.IO) {
        runCatchingDomain("el developer $id") {
            selectSingle<DeveloperDto>(
                filters = listOf("id" to "eq.$id"),
                columns = "*,profiles(email)",
            ).toDomain()
        }
    }

    override suspend fun update(profile: DeveloperProfile): DeveloperProfile =
        withContext(Dispatchers.IO) {
            runCatchingDomain("la actualización del perfil") {
                updateOne<DeveloperDto>(
                    filters = listOf("id" to "eq.${profile.id}"),
                    payload = profile.toUpdateDto(),
                ).toDomain().copy(email = profile.email)
                // El UPDATE no devuelve el email del profile embebido,
                // así que lo preservamos del original.
            }
        }
}
