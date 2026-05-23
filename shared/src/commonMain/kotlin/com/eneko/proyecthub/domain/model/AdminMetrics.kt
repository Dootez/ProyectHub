package com.eneko.proyecthub.domain.model

/**
 * Resultado de la función RPC `get_admin_metrics`. Alimenta los contadores
 * del dashboard del administrador.
 */
data class AdminMetrics(
    val totalDevelopers: Long,
    val totalCompanies: Long,
    val totalProjects: Long,
    val pendingProjects: Long,
)
