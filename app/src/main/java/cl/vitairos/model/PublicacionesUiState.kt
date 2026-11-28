package cl.vitairos.model

data class PublicacionesUiState(
    val publicaciones: List<Publicacion>? = null,
    val ocupado: Boolean = false,
    val mensaje: String? = null,
    val detalle: Publicacion? = null,
    val formulario: FormularioPublicacionState = FormularioPublicacionState()
)

data class FormularioPublicacionState(
    val titulo: String = "",
    val cuerpo: String = "",
    val idEditado: Int? = null,
    val errorTitulo: String? = null,
    val errorCuerpo: String? = null
)
