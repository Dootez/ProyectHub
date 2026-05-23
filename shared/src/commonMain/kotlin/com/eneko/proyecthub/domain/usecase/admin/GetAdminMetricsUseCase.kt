package com.eneko.proyecthub.domain.usecase.admin

import com.eneko.proyecthub.domain.model.AdminMetrics
import com.eneko.proyecthub.domain.repository.AdminMetricsRepository

/**
 * Panel del Admin: una sola llamada a la RPC `get_admin_metrics` que devuelve
 * los cuatro contadores agregados ya filtrados por rol.
 *
 * Nota: con la RPC ya **no necesitamos `async/await` desde el cliente** porque
 * el cómputo es atómico en el servidor (más rápido y consistente). La opción
 * paralela queda disponible si en un futuro hay métricas que no provengan de
 * la RPC.
 */
class GetAdminMetricsUseCase(private val repository: AdminMetricsRepository) {
    suspend operator fun invoke(): AdminMetrics = repository.getMetrics()
}
