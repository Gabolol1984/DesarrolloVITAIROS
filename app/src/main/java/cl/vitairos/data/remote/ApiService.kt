
package cl.vitairos.data.remote

import cl.vitairos.model.Publicacion
import cl.vitairos.model.UsersResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET("users")
    suspend fun obtenerUsuarios(): UsersResponse

    @GET("posts")
    suspend fun obtenerPublicaciones(
        @Query("_limit") limite: Int = 20
    ): List<Publicacion>

    @GET("posts/{id}")
    suspend fun obtenerPublicacion(
        @Path("id") id: Int
    ): Publicacion

    @POST("posts")
    suspend fun crearPublicacion(@Body publicacion: Publicacion): Publicacion

    @PUT("posts/{id}")
    suspend fun actualizarPublicacion(
        @Path("id") id: Int,
        @Body publicacion: Publicacion
    ): Publicacion

    @DELETE("posts/{id}")
    suspend fun eliminarPublicacion(
        @Path("id") id: Int
    ): Response<Unit>
}
