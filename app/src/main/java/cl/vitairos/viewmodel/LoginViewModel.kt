package cl.vitairos.viewmodel

import androidx.lifecycle.ViewModel
import cl.vitairos.model.LoginErrores
import cl.vitairos.model.LoginUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LoginViewModel : ViewModel() {
    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    private val _correoActivo = MutableStateFlow<String?>(null)
    val correoActivo: StateFlow<String?> = _correoActivo.asStateFlow()

    // Credenciales de prueba
    private val correoCorrecto = "admin@vitairos.cl"
    private val contrasenaCorrecta = "123456"
    private val patronCorreo = Regex("""[^\s@]+@[^\s@.]+(?:\.[^\s@.]+)+""")

    fun cambiarCorreo(correo: String) {
        _estado.update {
            it.copy(
                correo = correo,
                errores = it.errores.copy(correo = null, general = null)
            )
        }
    }

    fun cambiarContrasena(contrasena: String) {
        _estado.update {
            it.copy(
                contrasena = contrasena,
                errores = it.errores.copy(contrasena = null, general = null)
            )
        }
    }

    fun iniciarSesion(): Boolean {
        val actual = _estado.value
        val correo = actual.correo.trim()

        val errorCorreo = when {
            correo.isBlank() -> "Ingresa tu correo electrónico"
            !patronCorreo.matches(correo) -> "Ingresa un correo válido"
            else -> null
        }

        val errorContrasena =
            if (actual.contrasena.isBlank()) "Ingresa tu contraseña" else null

        if (errorCorreo != null || errorContrasena != null) {
            _estado.update {
                it.copy(
                    errores = LoginErrores(
                        correo = errorCorreo,
                        contrasena = errorContrasena
                    )
                )
            }
            return false
        }

        val accesoCorrecto = correo.equals(correoCorrecto, ignoreCase = true) &&
                actual.contrasena == contrasenaCorrecta

        if (!accesoCorrecto) {
            _estado.update {
                it.copy(
                    errores = LoginErrores(general = "Correo o contraseña incorrectos")
                )
            }
            return false
        }

        _estado.update { it.copy(errores = LoginErrores()) }
        _correoActivo.value = correo.lowercase()
        return true
    }

    fun cerrarSesion() {
        _correoActivo.value = null
        limpiarFormulario()
    }

    fun limpiarFormulario() {
        _estado.value = LoginUiState()
    }
}