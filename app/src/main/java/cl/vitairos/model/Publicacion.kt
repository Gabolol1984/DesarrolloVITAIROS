package cl.vitairos.model

import com.google.gson.annotations.SerializedName

data class Publicacion(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val titulo: String,
    @SerializedName("body") val cuerpo: String
)

data class PublicacionEntrada(
    @SerializedName("title") val titulo: String,
    @SerializedName("body") val cuerpo: String
)
