package cl.vitairos.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object AgendaReglas {
    private val hora = Regex("""([01]\d|2[0-3]):[0-5]\d""")
    private val fecha = Regex("""\d{4}-\d{2}-\d{2}""")

    fun validarHorario(dia: Int, inicio: String, fin: String, horarios: List<HorasDisponibles>): String? {
        if (dia !in 0..6) return "Selecciona un día válido"
        if (!hora.matches(inicio) || !hora.matches(fin)) return "Utiliza el formato HH:mm"
        if (inicio >= fin) return "La hora inicial debe ser menor que la final"
        if (minutos(fin) - minutos(inicio) < 60) return "El bloque debe durar al menos 60 minutos"
        if (horarios.any { it.dia == dia && inicio < it.fin && fin > it.inicio }) {
            return "Este horario se superpone con otro existente"
        }
        return null
    }

    fun permiteReserva(
        fechaElegida: String,
        horaElegida: String,
        horarios: List<HorasDisponibles>,
        ahora: Long = System.currentTimeMillis()
    ): Boolean {
        if (!fecha.matches(fechaElegida) || !hora.matches(horaElegida)) return false
        val formato = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { isLenient = false }
        val instante = runCatching { formato.parse("$fechaElegida $horaElegida")?.time }.getOrNull()
            ?: return false
        if (instante <= ahora) return false
        val calendario = Calendar.getInstance().apply { timeInMillis = instante }
        val dia = (calendario.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val seleccion = minutos(horaElegida)
        return horarios.any {
            it.disponible && it.dia == dia && cubreBloque(it, seleccion)
        }
    }

    private fun cubreBloque(horario: HorasDisponibles, seleccion: Int): Boolean {
        if (!hora.matches(horario.inicio) || !hora.matches(horario.fin)) return false
        val inicio = minutos(horario.inicio)
        return seleccion >= inicio && seleccion + 60 <= minutos(horario.fin) &&
                (seleccion - inicio) % 60 == 0
    }

    private fun minutos(valor: String): Int = valor.take(2).toInt() * 60 + valor.takeLast(2).toInt()
}
