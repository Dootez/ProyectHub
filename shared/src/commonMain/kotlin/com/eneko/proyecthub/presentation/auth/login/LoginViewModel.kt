package com.eneko.proyecthub.presentation.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Session
import com.eneko.proyecthub.domain.usecase.auth.SignInUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Pantalla de login. `state` empieza en `null` (idle) y sólo transiciona cuando
 * el usuario pulsa enviar.
 */
class LoginViewModel(
    private val signIn: SignInUseCase,
) : ViewModel() {

    data class Form(val email: String = "", val password: String = "")

    private val _form = MutableStateFlow(Form())
    val form: StateFlow<Form> = _form.asStateFlow()

    private val _state = MutableStateFlow<UiState<Session>?>(null)
    val state: StateFlow<UiState<Session>?> = _state.asStateFlow()

    fun onEmailChange(v: String) { _form.value = _form.value.copy(email = v) }
    fun onPasswordChange(v: String) { _form.value = _form.value.copy(password = v) }

    fun submit() {
        val (email, password) = _form.value
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = try {
                UiState.Success(signIn(email, password))
            } catch (e: DomainException) {
                UiState.Error(e.message ?: "Error desconocido.")
            } catch (e: Throwable) {
                UiState.Error(e.message ?: "Error inesperado.")
            }
        }
    }
}
