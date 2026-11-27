package cl.vitairos.data.repository

import cl.vitairos.data.remote.ApiService
import cl.vitairos.model.UsersResponse

class UsuarioRepository(
    private val apiService: ApiService
) {

    suspend fun obtenerUsuarios(): UsersResponse {
        return apiService.obtenerUsuarios()
    }
}
