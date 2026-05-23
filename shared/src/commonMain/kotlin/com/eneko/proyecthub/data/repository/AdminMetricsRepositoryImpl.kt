package com.eneko.proyecthub.data.repository

import com.eneko.proyecthub.core.network.SupabaseConfig
import com.eneko.proyecthub.core.network.runCatchingDomain
import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.data.remote.api.PostgrestApi
import com.eneko.proyecthub.data.remote.dto.AdminMetricsDto
import com.eneko.proyecthub.data.remote.dto.toDomain
import com.eneko.proyecthub.domain.model.AdminMetrics
import com.eneko.proyecthub.domain.repository.AdminMetricsRepository
import io.ktor.client.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

internal class AdminMetricsRepositoryImpl(
    client: HttpClient,
    config: SupabaseConfig,
) : AdminMetricsRepository, PostgrestApi(client, config, table = "_unused") {

    @Serializable
    private object EmptyParams

    override suspend fun getMetrics(): AdminMetrics = withContext(Dispatchers.IO) {
        runCatchingDomain("las métricas del admin") {
            // RPC con `RETURNS TABLE` → array. Cogemos la primera fila.
            val rows = rpc<List<AdminMetricsDto>>("get_admin_metrics", EmptyParams)
            rows.firstOrNull()?.toDomain()
                ?: throw DomainException.Unknown(IllegalStateException("RPC vacía"))
        }
    }
}
