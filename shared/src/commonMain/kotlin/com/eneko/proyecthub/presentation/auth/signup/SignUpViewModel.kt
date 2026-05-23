package com.eneko.proyecthub.presentation.auth.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eneko.proyecthub.core.result.DomainException
import com.eneko.proyecthub.core.result.UiState
import com.eneko.proyecthub.domain.model.Session
import com.eneko.proyecthub.domain.model.UserRole
import com.eneko.proyecthub.domain.usecase.auth.SignUpUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Alta. El campo metadata depende del rol elegido; el trigger
 * `handle_new_user` rellenará la tabla `developers` o `companies`.
 */
class SignUpViewModel(
    private val signUp: SignUpUseCase,
) : ViewModel() {

    data class Form(
        val email: String = "",
        val password: String = "",
        val role: UserRole = UserRole.DEVELOPER,
        // Developer
        val firstName: String = "",
        val lastName: String = "",
        val phone: String = "",
        // Company
        val companyName: String = "",
        val cif: String = "",
        val sector: String = "",
        val employees: String = "1",
    )

    private val _form = MutableStateFlow(Form())
    val form: StateFlow<Form> = _form.asStateFlow()

    private val _state = MutableStateFlow<UiState<Session>?>(null)
    val state: StateFlow<UiState<Session>?> = _state.asStateFlow()

    fun update(transform: (Form) -> Form) { _form.value = transform(_form.value) }

    fun submit() {
        val f = _form.value
        val metadata = when (f.role) {
            UserRole.DEVELOPER -> mapOf(
                "first_name" to f.firstName,
                "last_name" to f.lastName,
                "phone" to f.phone,
            )
            UserRole.COMPANY -> mapOf(
                "company_name" to f.companyName,
                "cif" to f.cif,
                "sector" to f.sector,
                "employee_count" to f.employees,
            )
            UserRole.ADMIN -> emptyMap()
        }
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = try {
                UiState.Success(signUp(f.email, f.password, f.role, metadata))
            } catch (e: DomainException) {
                UiState.Error(e.message ?: "Error desconocido.")
            } catch (e: Throwable) {
                UiState.Error(e.message ?: "Error inesperado.")
            }
        }
    }
}
