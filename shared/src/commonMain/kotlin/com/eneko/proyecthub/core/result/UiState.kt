package com.eneko.proyecthub.core.result

/**
 * Modelado canónico del estado de la UI expuesto por todos los `ViewModel`.
 *
 * Variancia `out T`: un `UiState<Project>` es asignable a `UiState<Any>`.
 * `Loading` y `Error` usan `Nothing` para encajar en cualquier flujo sin
 * especificar el genérico.
 */
sealed interface UiState<out T> {
    /** Estado inicial o petición en curso. La UI muestra un indicador. */
    data object Loading : UiState<Nothing>

    /** Operación completada con éxito; payload listo para renderizar. */
    data class Success<T>(val data: T) : UiState<T>

    /**
     * Operación fallida. `message` ya viene normalizado por
     * [DomainException]; seguro para pintar al usuario.
     */
    data class Error(val message: String) : UiState<Nothing>
}
