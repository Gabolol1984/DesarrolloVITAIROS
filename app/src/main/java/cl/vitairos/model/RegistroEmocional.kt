package cl.vitairos.model

enum class Emocion(val etiqueta: String, val simbolo: String) {
    ALEGRIA("Alegría", "🙂"),
    CALMA("Calma", "😌"),
    TRISTEZA("Tristeza", "😔"),
    ENOJO("Enojo", "😠"),
    PREOCUPACION("Preocupación", "😟")
}

data class RegistroEmocional(
    val id: Long,
    val emocion: Emocion,
    val intensidad: Int,
    val nota: String,
    val fecha: Long
)

data class EntradaEmocional(
    val emocion: Emocion,
    val intensidad: Int,
    val nota: String
)

data class BorradorEmocional(
    val id: Long? = null,
    val emocion: Emocion? = null,
    val intensidad: Int? = null,
    val nota: String = ""
) {
    fun validar(): EntradaEmocional? {
        val elegida = emocion ?: return null
        val nivel = intensidad?.takeIf { it in 1..5 } ?: return null
        if (nota.length > MAX_NOTA) return null
        return EntradaEmocional(elegida, nivel, nota.trim())
    }

    companion object {
        const val MAX_NOTA = 500
    }
}
