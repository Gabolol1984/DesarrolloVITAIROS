package cl.vitairos.data.repository

import cl.vitairos.data.remote.UsuariosApi
import cl.vitairos.model.UsersResponse

class UsuarioRepository(
    private val apiService: UsuariosApi
) {
    suspend fun obtenerUsuarios(): UsersResponse =
        apiService.obtenerUsuarios()
}