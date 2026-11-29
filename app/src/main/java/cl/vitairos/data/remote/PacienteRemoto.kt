package cl.vitairos.data.remote

import com.example.desarrollovitairos.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

data class PacienteRemoto(val id: Long? = null, val nombre: String, val correo: String, val aceptaTerminos: Boolean)
data class CitaRemota(val id: Long? = null, val correo: String, val motivo: String, val fecha: String)
interface PacientesApi {
    @GET("registros") suspend fun listar(): List<PacienteRemoto>
    @POST("registros") suspend fun crear(@Body item: PacienteRemoto): PacienteRemoto
    @PUT("registros/{id}") suspend fun editar(@Path("id") id: Long, @Body item: PacienteRemoto): PacienteRemoto
    @DELETE("registros/{id}") suspend fun eliminar(@Path("id") id: Long)
}
interface CitasApi {
    @GET("citas") suspend fun listar(): List<CitaRemota>
    @POST("citas") suspend fun crear(@Body item: CitaRemota): CitaRemota
    @PUT("citas/{id}") suspend fun editar(@Path("id") id: Long, @Body item: CitaRemota): CitaRemota
    @DELETE("citas/{id}") suspend fun eliminar(@Path("id") id: Long)
}
object GestionApi {
    private fun retrofit(url: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(url)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val pacientes: PacientesApi by lazy {
        retrofit(BuildConfig.PACIENTES_URL).create(PacientesApi::class.java)
    }

    val citas: CitasApi by lazy {
        retrofit(BuildConfig.CITAS_URL).create(CitasApi::class.java)
    }
}