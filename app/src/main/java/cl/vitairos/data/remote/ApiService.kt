package cl.vitairos.data.remote

//importo clase userresponse y retrofit para usar metodo http.get

import cl.vitairos.model.UsersResponse
import retrofit2.http.GET

interface ApiService {

    @GET("users")
    suspend fun obtenerUsuarios(): UsersResponse
}