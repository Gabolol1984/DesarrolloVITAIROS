package cl.vitairos.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.vitairos.data.remote.*
import cl.vitairos.model.ValidacionAgenda
import cl.vitairos.repository.GestionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GestionEstado(val pacientes: List<PacienteRemoto> = emptyList(), val citas: List<CitaRemota> = emptyList(), val ocupado: Boolean = false, val mensaje: String = "")
class GestionRemotaViewModel(private val repo: GestionRepository = GestionRepository()): ViewModel() {
    private val _estado = MutableStateFlow(GestionEstado())
    val estado = _estado.asStateFlow()
    private fun ejecutar(accion: suspend () -> Unit) {
        if (_estado.value.ocupado) return
        _estado.value = _estado.value.copy(ocupado = true, mensaje = "")
        viewModelScope.launch {
            try { accion() } catch (e: CancellationException) { throw e } catch (e: Exception) {
                _estado.value = _estado.value.copy(mensaje = "Error de comunicación: ${e.message ?: "sin detalle"}")
            } finally { _estado.value = _estado.value.copy(ocupado = false) }
        }
    }
    private suspend fun leer() {
        val p = repo.pacientes(); val c = repo.citas()
        _estado.value = _estado.value.copy(pacientes=p,citas=c)
    }
    fun cargar() = ejecutar { leer() }
    fun guardar(p: PacienteRemoto) {
        if (!ValidacionAgenda.textoValido(p.nombre) || !ValidacionAgenda.correoValido(p.correo) || !p.aceptaTerminos) {
            _estado.value = _estado.value.copy(mensaje="Nombre de 3 a 120 caracteres, correo válido y aceptación requeridos."); return
        }
        ejecutar { repo.guardar(p); leer(); _estado.value = _estado.value.copy(mensaje="Paciente guardado") }
    }
    fun guardar(c: CitaRemota) {
        if (!ValidacionAgenda.correoValido(c.correo) || !ValidacionAgenda.textoValido(c.motivo) || !ValidacionAgenda.fechaValida(c.fecha)) {
            _estado.value = _estado.value.copy(mensaje="Correo, motivo de 3 a 120 caracteres y fecha AAAA-MM-DD válidos requeridos."); return
        }
        ejecutar { repo.guardar(c); leer(); _estado.value = _estado.value.copy(mensaje="Cita guardada") }
    }
    fun borrarPaciente(id: Long) = ejecutar { repo.borrarPaciente(id); leer() }
    fun borrarCita(id: Long) = ejecutar { repo.borrarCita(id); leer() }
}
