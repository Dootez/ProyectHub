package com.eneko.proyecthub.data.repository

import com.eneko.proyecthub.core.network.SupabaseConfig
import com.eneko.proyecthub.core.network.runCatchingDomain
import com.eneko.proyecthub.data.remote.api.PostgrestApi
import com.eneko.proyecthub.domain.model.AdminMetrics
import com.eneko.proyecthub.domain.repository.AdminMetricsRepository
import io.ktor.client.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Implementación sin RPC: calcula las métricas con 4 queries paralelas
 * directas a las tablas `profiles` y `projects`.
 *
 * Se selecciona únicamente `id` para minimizar la transferencia de datos.
 * Para volúmenes de adminitración (cientos o pocos miles de filas) esto
 * es más que suficiente y elimina la dependencia de la función SQL
 * `get_admin_metrics`.
 */
internal class AdminMetricsRepositoryImpl(
    client: HttpClient,
    config: SupabaseConfig,
) : AdminMetricsRepository {

    /** Auxiliar mínimo para contar filas — solo necesitamos el id. */
    @Serializable
    private data class IdOnly(@SerialName("id") val id: String)

    @Serializable
    private data class ProjectIdOnly(@SerialName("id") val id: Long)

    private val profilesApi = object : PostgrestApi(client, config, table = "profiles") {
        suspend fun countWhere(filters: List<Pair<String, String>>): Long =
            selectMany<IdOnly>(filters = filters, columns = "id").size.toLong()
    }

    private val projectsApi = object : PostgrestApi(client, config, table = "projects") {
        suspend fun countWhere(filters: List<Pair<String, String>> = emptyList()): Long =
            selectMany<ProjectIdOnly>(filters = filters, columns = "id").size.toLong()
    }

    override suspend fun getMetrics(): AdminMetrics = withContext(Dispatchers.IO) {
        runCatchingDomain("las métricas del admin") {
            coroutineScope {
                val devs     = async { profilesApi.countWhere(listOf("role" to "eq.developer")) }
                val companies = async { profilesApi.countWhere(listOf("role" to "eq.company")) }
                val projects  = async { projectsApi.countWhere() }
                val pending   = async { projectsApi.countWhere(listOf("status" to "eq.pending")) }

                AdminMetrics(
                    totalDevelopers = devs.await(),
                    totalCompanies  = companies.await(),
                    totalProjects   = projects.await(),
                    pendingProjects = pending.await(),
                )
            }
        }
    }
}
