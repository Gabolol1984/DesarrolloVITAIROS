package cl.vitairos.model

object ValidacionAgenda {
    private val hora = Regex("(?:[01][0-9]|2[0-3]):[0-5][0-9]")
    private val correo = Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")
    fun minutos(valor: String): Int? = if (hora.matches(valor)) valor.take(2).toInt() * 60 + valor.takeLast(2).toInt() else null
    fun bloque(dia: Int, inicio: String, fin: String): String? {
        if (dia !in 0..6) return "Día inválido"
        val a = minutos(inicio) ?: return "Utiliza el formato HH:mm"
        val b = minutos(fin) ?: return "Utiliza el formato HH:mm"
        if (b <= a) return "La hora inicial debe ser menor que la final"
        if (b-a < 60) return "El bloque debe durar al menos 60 minutos"
        return null
    }
    fun correoValido(valor: String) = correo.matches(valor.trim())
    fun textoValido(valor: String) = valor.trim().length in 3..120
    fun fechaValida(valor: String): Boolean {
        if (!Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}").matches(valor)) return false
        return runCatching { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply { isLenient = false }.parse(valor) != null }.getOrDefault(false)
    }
}
