package cl.vitairos.repository

import cl.vitairos.data.remote.RetrofitInstance
import cl.vitairos.model.Publicacion
import cl.vitairos.model.PublicacionEntrada

class LoginRepository {

    private val publicaciones = PublicacionRepository(RetrofitInstance.externa)

    suspend fun obtenerPublicaciones(): List<Publicacion> =
        publicaciones.listar()

    suspend fun obtenerDetalle(id: Int): Publicacion =
        publicaciones.detalle(id)

    suspend fun crear(publicacion: Publicacion): Publicacion =
        publicaciones.crear(
            PublicacionEntrada(publicacion.titulo, publicacion.cuerpo)
        )

    suspend fun actualizar(publicacion: Publicacion): Publicacion =
        publicaciones.actualizar(
            publicacion.id,
            PublicacionEntrada(publicacion.titulo, publicacion.cuerpo)
        )

    suspend fun eliminar(id: Int) =
        publicaciones.eliminar(id)
}