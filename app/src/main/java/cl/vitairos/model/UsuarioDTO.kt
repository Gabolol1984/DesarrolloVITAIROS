package cl.vitairos.model

//esta clase representara la informacion que recibiremos desde el JSON
data class UsuarioDTO (
    val id: Int,
    val firstName: String,
    val lastname: String,
    val email: String,
    val image: String
)

data class UsersResponse(
    val users: List<UsuarioDTO>,
    val total: Int
)
