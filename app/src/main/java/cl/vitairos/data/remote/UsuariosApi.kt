package cl.vitairos.data.remote
import cl.vitairos.model.UsersResponse
import retrofit2.http.GET
interface UsuariosApi {
    @GET("users") suspend fun obtenerUsuarios(): UsersResponse
}
