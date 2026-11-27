package cl.vitairos.repository

import cl.vitairos.data.remote.RetrofitInstance
import cl.vitairos.model.Publicacion
import retrofit2.HttpException

class PublicacionRepository {

    private val api = RetrofitInstance.api

    suspend fun listar(): List<Publicacion> =
        api.obtenerPublicaciones()

    suspend fun detalle(id: Int): Publicacion =
        api.obtenerPublicacion(id)

    suspend fun crear(item: Publicacion): Publicacion =
        api.crearPublicacion(item)

    suspend fun actualizar(item: Publicacion): Publicacion =
        api.actualizarPublicacion(item.id, item)

    suspend fun eliminar(id: Int) {
        val respuesta = api.eliminarPublicacion(id)

        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }
    }
}
