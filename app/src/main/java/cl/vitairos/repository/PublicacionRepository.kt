package cl.vitairos.repository

import cl.vitairos.data.remote.ApiService
import cl.vitairos.model.PublicacionEntrada
import retrofit2.HttpException

class PublicacionRepository(private val api: ApiService) {
    suspend fun listar() = api.obtenerPublicaciones()
    suspend fun detalle(id: Int) = api.obtenerPublicacion(id)
    suspend fun crear(entrada: PublicacionEntrada) = api.crearPublicacion(entrada)
    suspend fun actualizar(id: Int, entrada: PublicacionEntrada) =
        api.actualizarPublicacion(id, entrada)

    suspend fun eliminar(id: Int) {
        val respuesta = api.eliminarPublicacion(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}
