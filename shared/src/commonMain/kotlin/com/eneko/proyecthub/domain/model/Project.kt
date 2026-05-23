package com.eneko.proyecthub.domain.model

/**
 * Estados de moderación de una oferta. Mapeo 1:1 con el enum `project_status`
 * de Postgres (`'pending' | 'validated' | 'rejected'`).
 *
 * **Nota terminológica**: el SQL llama "validated" a lo que el negocio
 * coloquialmente entiende como "aprobado". La constante se llama `VALIDATED`
 * para que el código sea literal con la base de datos y evitar dobles
 * traducciones.
 */
enum class ProjectStatus(val raw: String) {
    PENDING("pending"),
    VALIDATED("validated"),
    REJECTED("rejected");

    companion object {
        fun fromRaw(raw: String?): ProjectStatus =
            entries.firstOrNull { it.raw == raw } ?: PENDING
    }
}

/**
 * Oferta de trabajo. `id` es `BIGINT` en BBDD; se modela como `Long` para
 * evitar conversiones costosas. `techStack` mapea al `text[]` `tech_stack`.
 */
data class Project(
    val id: Long,
    val companyId: String,
    val title: String,
    val description: String,
    val techStack: List<String>,
    val experienceLevel: String,
    val budget: Double,
    val status: ProjectStatus,
    val createdAt: String? = null,
)
