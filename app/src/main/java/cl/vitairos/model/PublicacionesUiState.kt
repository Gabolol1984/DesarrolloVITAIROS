package cl.vitairos.model

sealed interface PublicacionesUiState {
    data object Cargando : PublicacionesUiState
    data class Exito(val publicaciones: List<Publicacion>) : PublicacionesUiState
    data class Error(val mensaje: String) : PublicacionesUiState
}

data class FormularioPublicacionState(
    val titulo: String = "",
    val cuerpo: String = "",
    val editando: Publicacion? = null,
    val enviando: Boolean = false,
    val mensaje: String? = null
)
