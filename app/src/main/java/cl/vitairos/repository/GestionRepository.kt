package cl.vitairos.repository
import cl.vitairos.data.remote.*
class GestionRepository(private val pacientes: PacientesApi = GestionApi.pacientes, private val citas: CitasApi = GestionApi.citas) {
    suspend fun pacientes() = pacientes.listar()
    suspend fun citas() = citas.listar()
    suspend fun guardar(p: PacienteRemoto) = p.id?.let { pacientes.editar(it,p) } ?: pacientes.crear(p)
    suspend fun guardar(c: CitaRemota) = c.id?.let { citas.editar(it,c) } ?: citas.crear(c)
    suspend fun borrarPaciente(id: Long) = pacientes.eliminar(id)
    suspend fun borrarCita(id: Long) = citas.eliminar(id)
}
