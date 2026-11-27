package cl.vitairos.repository

import android.content.Context
import cl.vitairos.data.AgendaDatabaseHelper
import cl.vitairos.model.HorasDisponibles

/** Única puerta de acceso a la agenda SQLite existente. Conserva su esquema. */
class AgendaRepository(context: Context) {
    private val db = AgendaDatabaseHelper(context.applicationContext)
    fun obtenerHorarios(id: String) = db.obtenerHorarios(id)
    fun guardarHorario(id: String, horario: HorasDisponibles) = db.guardarHorario(id, horario)
    fun eliminarHorario(id: String, horario: HorasDisponibles) = db.eliminarHorario(id, horario)
    fun cambiarDisponibilidad(id: String, horario: HorasDisponibles) = db.cambiarDisponibilidad(id, horario)
    fun horasReservadas(id: String, fecha: String) = db.horasReservadas(id, fecha)
    fun reservarCita(correo: String, id: String, fecha: String, hora: String) = db.reservarCita(correo, id, fecha, hora)
    fun cerrar() = db.close()
}
