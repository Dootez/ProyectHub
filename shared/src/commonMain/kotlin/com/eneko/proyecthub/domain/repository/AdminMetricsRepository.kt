package com.eneko.proyecthub.domain.repository

import com.eneko.proyecthub.domain.model.AdminMetrics

/** Encapsula la llamada a la RPC `get_admin_metrics`. */
interface AdminMetricsRepository {
    suspend fun getMetrics(): AdminMetrics
}
