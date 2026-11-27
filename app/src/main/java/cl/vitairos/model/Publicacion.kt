package cl.vitairos.model

import com.google.gson.annotations.SerializedName

/** Modelo JSON de JSONPlaceholder. Los nombres de red se conservan con @SerializedName. */
data class Publicacion(
    @SerializedName("userId") val idUsuario: Int = 1,
    @SerializedName("id") val id: Int = 0,
    @SerializedName("title") val titulo: String,
    @SerializedName("body") val cuerpo: String
)
