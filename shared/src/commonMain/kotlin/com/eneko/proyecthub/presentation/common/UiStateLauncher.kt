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
