package com.eneko.proyecthub.data.repository

import com.eneko.proyecthub.core.network.SupabaseConfig
import com.eneko.proyecthub.core.network.runCatchingDomain
import com.eneko.proyecthub.data.remote.api.PostgrestApi
import com.eneko.proyecthub.data.remote.dto.CompanyDto
import com.eneko.proyecthub.data.remote.dto.toDomain
import com.eneko.proyecthub.data.remote.dto.toUpdateDto
import com.eneko.proyecthub.domain.model.CompanyProfile
import com.eneko.proyecthub.domain.repository.CompanyRepository
import io.ktor.client.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class CompanyRepositoryImpl(
    client: HttpClient,
    config: SupabaseConfig,
) : CompanyRepository, PostgrestApi(client, config, table = "companies") {

    override suspend fun getById(id: String): CompanyProfile = withContext(Dispatchers.IO) {
        runCatchingDomain("la empresa $id") {
            selectSingle<CompanyDto>(
                filters = listOf("id" to "eq.$id"),
                columns = "*,profiles(email)",
            ).toDomain()
        }
    }

    override suspend fun update(profile: CompanyProfile): CompanyProfile =
        withContext(Dispatchers.IO) {
            runCatchingDomain("la actualización de la empresa") {
                updateOne<CompanyDto>(
                    filters = listOf("id" to "eq.${profile.id}"),
                    payload = profile.toUpdateDto(),
                ).toDomain().copy(email = profile.email)
            }
        }
}
