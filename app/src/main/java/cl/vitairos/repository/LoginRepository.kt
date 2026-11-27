
package cl.vitairos.repository

import cl.vitairos.data.remote.RetrofitInstance
import cl.vitairos.model.Publicacion
import retrofit2.HttpException

class LoginRepository {

    private val api = RetrofitInstance.api

    // READ - Obtener todas las publicaciones.
    suspend fun obtenerPublicaciones(): List<Publicacion> =
        api.obtenerPublicaciones()

    // READ - Obtener una publicación por ID.
    suspend fun obtenerDetalle(id: Int): Publicacion =
        api.obtenerPublicacion(id)

    // CREATE - Crear una publicación.
    suspend fun crear(publicacion: Publicacion): Publicacion =
        api.crearPublicacion(publicacion)

    // UPDATE - Actualizar una publicación.
    suspend fun actualizar(publicacion: Publicacion): Publicacion =
        api.actualizarPublicacion(publicacion.id, publicacion)

    // DELETE - Eliminar una publicación.
    suspend fun eliminar(id: Int) {
        val respuesta = api.eliminarPublicacion(id)

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }
    }
}
