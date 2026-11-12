package com.example.appurale3.auth.presentation.register

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appurale3.auth.data.AuthRepository
import com.example.appurale3.auth.presentation.common.toSpanishAuthMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val loading: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    val error: String? = null          // error general que viene de Firebase
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {

    private val _ui = MutableStateFlow(RegisterUiState())
    val ui: StateFlow<RegisterUiState> = _ui

    sealed interface RegisterEvent {
        data object Success : RegisterEvent
    }

    private val _event = MutableSharedFlow<RegisterEvent>(replay = 0)
    val event = _event.asSharedFlow()

    fun clearErrors() = _ui.update {
        it.copy(emailError = null, passwordError = null, confirmError = null, error = null)
    }

    fun register(email: String, pass: String, confirm: String) {
        val cleanEmail = email.trim()

        // Validaciones locales (antes de llamar a Firebase), todas en español
        val emailError = if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches())
            "Escribe un correo válido, por ejemplo nombre@correo.com" else null
        val passwordError = if (pass.length < 6)
            "La contraseña debe tener al menos 6 caracteres" else null
        val confirmError = if (pass != confirm)
            "Las contraseñas no coinciden" else null

        if (emailError != null || passwordError != null || confirmError != null) {
            _ui.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmError = confirmError,
                    error = null
                )
            }
            return
        }

        viewModelScope.launch {
            _ui.update { RegisterUiState(loading = true) }

            val r = repo.register(cleanEmail, pass)

            if (r.isSuccess) {
                _ui.update { RegisterUiState() }
                _event.emit(RegisterEvent.Success)
            } else {
                _ui.update {
                    RegisterUiState(
                        error = r.exceptionOrNull()?.toSpanishAuthMessage()
                            ?: "Ocurrió un error inesperado. Intenta de nuevo."
                    )
                }
            }
        }
    }
}