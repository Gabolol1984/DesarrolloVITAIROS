package cl.vitairos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.vitairos.model.FormularioPublicacionState
import cl.vitairos.model.Publicacion
import cl.vitairos.model.PublicacionesUiState
import cl.vitairos.repository.PublicacionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/** MVVM: coordina peticiones, validación y estados visibles para Compose. */
class PublicacionesViewModel(
    private val repository: PublicacionRepository = PublicacionRepository()
) : ViewModel() {
    private val _estado = MutableStateFlow<PublicacionesUiState>(PublicacionesUiState.Cargando)
    val estado = _estado.asStateFlow()
    private val _formulario = MutableStateFlow(FormularioPublicacionState())
    val formulario = _formulario.asStateFlow()
    private var idLocal = 0
    private val _detalle = MutableStateFlow<Publicacion?>(null)
    val detalle = _detalle.asStateFlow()

    init { cargar() }

    fun cargar() {
        _estado.value = PublicacionesUiState.Cargando
        viewModelScope.launch {
            try { _estado.value = PublicacionesUiState.Exito(repository.listar()) }
            catch (e: IOException) { _estado.value = PublicacionesUiState.Error("Sin conexión. Comprueba Internet e inténtalo de nuevo.") }
            catch (e: HttpException) { _estado.value = PublicacionesUiState.Error("El servidor respondió HTTP ${e.code()}.") }
            catch (e: Exception) { _estado.value = PublicacionesUiState.Error(e.localizedMessage ?: "Error inesperado.") }
        }
    }

    fun cargarDetalle(id: Int) {
        viewModelScope.launch {
            try { _detalle.value = repository.detalle(id) }
            catch (e: Exception) { _formulario.update { it.copy(mensaje = "No se pudo cargar el detalle: ${e.localizedMessage ?: "error de red"}") } }
        }
    }
    fun cerrarDetalle() { _detalle.value = null }

    fun cambiarTitulo(value: String) { _formulario.update { it.copy(titulo = value, mensaje = null) } }
    fun cambiarCuerpo(value: String) { _formulario.update { it.copy(cuerpo = value, mensaje = null) } }
    fun editar(item: Publicacion) { _formulario.value = FormularioPublicacionState(item.titulo, item.cuerpo, item) }
    fun cancelar() { _formulario.value = FormularioPublicacionState() }

    fun guardar() {
        val f = _formulario.value
        if (f.titulo.isBlank()) { _formulario.update { it.copy(mensaje = "El título es obligatorio.") }; return }
        viewModelScope.launch {
            _formulario.update { it.copy(enviando = true, mensaje = null) }
            try {
                val enviado = f.editando?.copy(titulo = f.titulo.trim(), cuerpo = f.cuerpo.trim())
                    ?: Publicacion(titulo = f.titulo.trim(), cuerpo = f.cuerpo.trim())
                val respuesta = if (f.editando == null) repository.crear(enviado) else if (enviado.id in 1..100) repository.actualizar(enviado) else enviado
                // JSONPlaceholder simula escrituras y devuelve id 101 para cada POST. Se asigna id local único.
                val resultado = if (f.editando == null) respuesta.copy(id = --idLocal) else respuesta
                val current = (_estado.value as? PublicacionesUiState.Exito)?.publicaciones.orEmpty()
                val next = if (f.editando == null) listOf(resultado) + current else current.map { if (it.id == resultado.id) resultado else it }
                _estado.value = PublicacionesUiState.Exito(next)
                _formulario.value = FormularioPublicacionState(mensaje = if (f.editando == null) "Creación simulada: el servidor no persiste el registro." else "Cambios aplicados en esta sesión.")
            } catch (e: Exception) { _formulario.update { it.copy(enviando = false, mensaje = "No se pudo guardar: ${e.localizedMessage ?: "error de red"}") } }
        }
    }

    fun eliminar(item: Publicacion) {
        viewModelScope.launch {
            try {
                repository.eliminar(item.id)
                val current = (_estado.value as? PublicacionesUiState.Exito)?.publicaciones.orEmpty()
                _estado.value = PublicacionesUiState.Exito(current.filterNot { it.id == item.id })
            } catch (e: Exception) { _estado.value = PublicacionesUiState.Error("No se pudo eliminar: ${e.localizedMessage ?: "error de red"}") }
        }
    }
}
