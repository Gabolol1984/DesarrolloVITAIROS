package cl.vitairos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.vitairos.model.FormularioPublicacionState
import cl.vitairos.model.Publicacion
import cl.vitairos.model.PublicacionEntrada
import cl.vitairos.model.PublicacionesUiState
import cl.vitairos.repository.PublicacionRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

class PublicacionesViewModel(
    private val repository: PublicacionRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(PublicacionesUiState())
    val estado = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() = consultar { copia ->
        copia.copy(publicaciones = repository.listar())
    }

    fun cargarDetalle(id: Int) = consultar { copia ->
        copia.copy(detalle = repository.detalle(id))
    }

    fun cerrarDetalle() = _estado.update { it.copy(detalle = null) }

    fun cambiarTitulo(valor: String) = actualizarFormulario {
        it.copy(titulo = valor, errorTitulo = null)
    }

    fun cambiarCuerpo(valor: String) = actualizarFormulario {
        it.copy(cuerpo = valor, errorCuerpo = null)
    }

    fun editar(item: Publicacion) = actualizarFormulario {
        FormularioPublicacionState(
            titulo = item.titulo,
            cuerpo = item.cuerpo,
            idEditado = item.id
        )
    }

    fun cancelar() = actualizarFormulario { FormularioPublicacionState() }

    fun guardar() {
        val actual = _estado.value
        if (actual.ocupado || actual.publicaciones == null) return

        val formulario = actual.formulario
        val titulo = formulario.titulo.trim()
        val cuerpo = formulario.cuerpo.trim()
        val errorTitulo = validar(titulo, "título", 100)
        val errorCuerpo = validar(cuerpo, "contenido", 1000)

        if (errorTitulo != null || errorCuerpo != null) {
            actualizarFormulario {
                it.copy(errorTitulo = errorTitulo, errorCuerpo = errorCuerpo)
            }
            return
        }

        consultar { copia ->
            val entrada = PublicacionEntrada(titulo, cuerpo)
            val id = formulario.idEditado
            val guardada = if (id == null) {
                repository.crear(entrada)
            } else {
                repository.actualizar(id, entrada)
            }

            val lista = copia.publicaciones.orEmpty()
            val actualizada = if (id == null) {
                (listOf(guardada) + lista).take(20)
            } else {
                lista.map { if (it.id == id) guardada else it }
            }

            copia.copy(
                publicaciones = actualizada,
                formulario = FormularioPublicacionState(),
                mensaje = if (id == null) "Publicación creada." else "Cambios guardados."
            )
        }
    }

    fun eliminar(id: Int) = consultar { copia ->
        repository.eliminar(id)
        copia.copy(
            publicaciones = copia.publicaciones.orEmpty().filterNot { it.id == id },
            formulario = copia.formulario.takeUnless { it.idEditado == id }
                ?: FormularioPublicacionState(),
            mensaje = "Publicación eliminada."
        )
    }

    private fun actualizarFormulario(
        cambiar: (FormularioPublicacionState) -> FormularioPublicacionState
    ) {
        _estado.update {
            if (it.ocupado) it
            else it.copy(formulario = cambiar(it.formulario), mensaje = null)
        }
    }

    private fun consultar(
        operacion: suspend (PublicacionesUiState) -> PublicacionesUiState
    ) {
        val anterior = _estado.value
        if (anterior.ocupado) return

        val enCurso = anterior.copy(ocupado = true, mensaje = null)
        _estado.value = enCurso

        viewModelScope.launch {
            try {
                _estado.value = operacion(enCurso).copy(ocupado = false)
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (error: Exception) {
                val mensaje = when (error) {
                    is HttpException -> "El servicio respondió HTTP ${error.code()}. Puedes volver a intentar."
                    is IOException -> "No se pudo conectar. Revisa la conexión y que el servicio esté activo."
                    else -> "No se pudo procesar la respuesta del servicio."
                }
                _estado.value = enCurso.copy(ocupado = false, mensaje = mensaje)
            }
        }
    }

    private fun validar(valor: String, campo: String, maximo: Int): String? = when {
        valor.isBlank() -> "Ingresa el $campo."
        valor.length > maximo -> "El $campo admite hasta $maximo caracteres."
        else -> null
    }
}