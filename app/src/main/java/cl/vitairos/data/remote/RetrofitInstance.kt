package cl.vitairos.data.remote

import com.example.desarrollovitairos.BuildConfig
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    private val cliente = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val externa: ApiService by lazy {
        crearApi("https://jsonplaceholder.typicode.com/")
    }

    val propia: ApiService? by lazy {
        BuildConfig.VITAIROS_API_URL
            .takeIf { it.isNotBlank() }
            ?.let(::crearApi)
    }

    private fun crearApi(url: String): ApiService =
        Retrofit.Builder()
            .baseUrl(url)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
}