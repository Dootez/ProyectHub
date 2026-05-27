package com.eneko.proyecthub.presentation.common

import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.core.result.UiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * Helper común a todos los `ViewModel`: pone [target] en Loading, lanza [block]
 * en una coroutine y publica `Success` o `Error` según el resultado. Centraliza
 * la traducción `DomainException → mensaje`.
 */
internal fun <T> CoroutineScope.launchUiState(
    target: MutableStateFlow<UiState<T>>,
    block: suspend () -> T,
) {
    target.value = UiState.Loading
    launch {
        target.value = try {
            UiState.Success(block())
        } catch (e: DomainException) {
            UiState.Error(e.message ?: "Error desconocido.")
        } catch (e: Throwable) {
            UiState.Error(e.message ?: "Error inesperado.")
        }
    }
}

/**
 * Variante para pull-to-refresh: **no** transiciona a `Loading`, así el
 * contenido previo sigue visible mientras el indicador de pull-to-refresh
 * comunica el progreso. Marca [isRefreshing] mientras dura la operación.
 *
 * Si el fetch falla, el `target` pasa a `Error` (sobrescribe el `Success`
 * previo). Si quieres preservar el `Success` y solo mostrar un mensaje, hazlo
 * en la pantalla con un `SnackBar` en lugar de usar esta variante.
 */
internal fun <T> CoroutineScope.launchRefresh(
    target: MutableStateFlow<UiState<T>>,
    isRefreshing: MutableStateFlow<Boolean>,
    block: suspend () -> T,
) {
    isRefreshing.value = true
    launch {
        try {
            target.value = UiState.Success(block())
        } catch (e: DomainException) {
            target.value = UiState.Error(e.message ?: "Error desconocido.")
        } catch (e: Throwable) {
            target.value = UiState.Error(e.message ?: "Error inesperado.")
        } finally {
            isRefreshing.value = false
        }
    }
}
