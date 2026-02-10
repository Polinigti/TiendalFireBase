package com.polini.tiendavirtual.auth

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val cargando: Boolean = false,
    val error: String? = null
)

class AuthViewModel(
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    fun cambiarEmail(nuevo: String) = _uiState.update { it.copy(email = nuevo, error = null) }
    fun cambiarPassword(nuevo: String) = _uiState.update { it.copy(password = nuevo, error = null) }
    fun limpiarError() = _uiState.update { it.copy(error = null) }

    fun login(onOk: () -> Unit) {
        val email = uiState.value.email.trim()
        val pass = uiState.value.password

        if (email.isBlank() || pass.isBlank()) {
            _uiState.update { it.copy(error = "Rellena email y contraseña") }
            return
        }

        _uiState.update { it.copy(cargando = true, error = null) }

        auth.signInWithEmailAndPassword(email, pass)
            .addOnSuccessListener {
                _uiState.update { it.copy(cargando = false) }
                onOk()
            }
            .addOnFailureListener { e ->
                _uiState.update { it.copy(cargando = false, error = e.message ?: "Error al iniciar sesión") }
            }
    }

    fun registrar(onOk: () -> Unit) {
        val email = uiState.value.email.trim()
        val pass = uiState.value.password

        if (email.isBlank() || pass.length < 6) {
            _uiState.update { it.copy(error = "Email válido y contraseña (mín. 6)") }
            return
        }

        _uiState.update { it.copy(cargando = true, error = null) }

        auth.createUserWithEmailAndPassword(email, pass)
            .addOnSuccessListener {
                _uiState.update { it.copy(cargando = false) }
                onOk()
            }
            .addOnFailureListener { e ->
                _uiState.update { it.copy(cargando = false, error = e.message ?: "Error al registrarse") }
            }
    }
}
