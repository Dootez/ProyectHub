package com.eneko.proyecthub.domain.model

/**
 * Ciclo de vida de una postulación. Mapeo 1:1 con el enum
 * `application_status` (`'unread' | 'read' | 'in_progress' | 'rejected' |
 * 'accepted' | 'withdrawn'`).
 *
 * Transiciones esperadas:
 *  - INSERT en BBDD → [UNREAD].
 *  - Empresa abre el CV del candidato → [READ] (UPDATE directo desde el
 *    backend móvil; no hay RPC dedicada en el esquema actual).
 *  - Empresa marca manualmente desde el Dropdown → [IN_PROGRESS] /
 *    [ACCEPTED] / [REJECTED].
 *  - El propio Dev retira su candidatura → [WITHDRAWN].
 */
enum class ApplicationStatus(val raw: String) {
    UNREAD("unread"),
    READ("read"),
    IN_PROGRESS("in_progress"),
    REJECTED("rejected"),
    ACCEPTED("accepted"),
    WITHDRAWN("withdrawn");

    companion object {
        fun fromRaw(raw: String?): ApplicationStatus =
            entries.firstOrNull { it.raw == raw } ?: UNREAD
    }
}

/**
 * Postulación. `id` y `projectId` son `BIGINT` → `Long`.
 *
 * - [updatedAt]: timestamp del último cambio de estado; relleno por el trigger
 *   `applications_set_updated_at` en Postgres. Null sólo en postulaciones muy
 *   antiguas creadas antes del trigger.
 * - [archived]: flag local de archivo. La fila persiste en BBDD; sólo se
 *   oculta del listado activo cuando `archived = true`.
 */
data class Application(
    val id: Long,
    val projectId: Long,
    val developerId: String,
    val status: ApplicationStatus,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val archived: Boolean = false,
)
