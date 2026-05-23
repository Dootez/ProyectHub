package com.eneko.proyecthub.data.remote.dto

import com.eneko.proyecthub.domain.model.AdminMetrics
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * PostgREST devuelve el resultado de una función `RETURNS TABLE(...)` como
 * array de objetos JSON, así que `getMetrics()` decodifica `List<AdminMetricsDto>`
 * y se queda con la primera fila.
 */
@Serializable
internal data class AdminMetricsDto(
    @SerialName("total_developers") val totalDevelopers: Long,
    @SerialName("total_companies") val totalCompanies: Long,
    @SerialName("total_projects") val totalProjects: Long,
    @SerialName("pending_projects") val pendingProjects: Long,
)

internal fun AdminMetricsDto.toDomain(): AdminMetrics = AdminMetrics(
    totalDevelopers = totalDevelopers,
    totalCompanies = totalCompanies,
    totalProjects = totalProjects,
    pendingProjects = pendingProjects,
)
