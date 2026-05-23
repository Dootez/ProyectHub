package com.eneko.proyecthub.core.result

/**
 * Jerarquía cerrada de errores de dominio.
 *
 * La capa de datos intercepta excepciones de Ktor / PostgREST y las convierte
 * en uno de estos tipos para que `presentation/` no conozca detalles del
 * transporte. Los `ViewModel` consumen estos tipos para decidir mensajes y
 * acciones (p. ej. forzar logout si llega [Authentication]).
 */
sealed class DomainException(message: String, cause: Throwable? = null) : Exception(message, cause) {

    /** Sin conectividad, timeouts o 5xx. */
    class Network(cause: Throwable? = null) :
        DomainException("No se pudo contactar con el servidor. Comprueba tu conexión.", cause)

    /** JWT inválido, expirado o credenciales rechazadas (401/403). */
    class Authentication(detail: String? = null, cause: Throwable? = null) :
        DomainException(detail ?: "Tu sesión ha expirado. Inicia sesión de nuevo.", cause)

    /** Recurso no existente (404 o `single()` vacío). */
    class NotFound(resource: String, cause: Throwable? = null) :
        DomainException("No se encontró $resource.", cause)

    /** Conflicto de negocio: duplicado, restricción rota, transición inválida. */
    class Conflict(detail: String, cause: Throwable? = null) :
        DomainException(detail, cause)

    /** Datos inválidos antes de salir del cliente (no llega a la red). */
    class Validation(detail: String) : DomainException(detail)

    /** Catch-all para errores que aún así no deben crashear la app. */
    class Unknown(cause: Throwable? = null) :
        DomainException("Ha ocurrido un error inesperado.", cause)
}
