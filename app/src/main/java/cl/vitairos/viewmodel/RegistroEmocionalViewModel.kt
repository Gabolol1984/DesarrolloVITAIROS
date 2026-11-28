package cl.vitairos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.vitairos.model.BorradorEmocional
import cl.vitairos.model.RegistroEmocional
import cl.vitairos.repository.DiarioEmocional
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EstadoDiario(
    val registros: List<RegistroEmocional>? = null,
    val ocupado: Boolean = false,
    val error: String? = null
)

class RegistroEmocionalViewModel(private val diario: DiarioEmocional) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoDiario())
    val estado = _estado.asStateFlow()

    init { cargar() }

    fun cargar() = operar("No se pudo cargar el historial.") { diario.listar() }

    fun guardar(borrador: BorradorEmocional, alGuardar: () -> Unit) {
        val entrada = borrador.validar() ?: return
        operar("No se pudo guardar el registro.", alGuardar) { actual ->
            val anterior = borrador.id?.let { id -> actual.first { it.id == id } }
            val guardado = diario.guardar(anterior, entrada)
            if (anterior == null) listOf(guardado) + actual
            else actual.map { if (it.id == guardado.id) guardado else it }
        }
    }

    fun eliminar(id: Long) = operar("No se pudo eliminar el registro.") { actual ->
        check(diario.eliminar(id))
        actual.filterNot { it.id == id }
    }

    private fun operar(
        mensaje: String,
        alCompletar: () -> Unit = {},
        accion: suspend (List<RegistroEmocional>) -> List<RegistroEmocional>
    ) {
        val anterior = _estado.value
        if (anterior.ocupado) return
        _estado.value = anterior.copy(ocupado = true, error = null)
        viewModelScope.launch {
            val resultado = try {
                accion(anterior.registros.orEmpty())
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                _estado.value = anterior.copy(ocupado = false, error = mensaje)
                return@launch
            }
            _estado.value = EstadoDiario(registros = resultado)
            alCompletar()
        }
    }
}
