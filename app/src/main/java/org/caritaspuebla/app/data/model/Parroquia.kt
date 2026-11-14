package org.caritaspuebla.app.data.model



import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Parroquia(
    val id: String,
    val nombre: String? = null,
    val decanato: String? = null,
    val direccion: String? = null,
    val telefono1: String? = null,
    val telefono2: String? = null,
    val coordenadas: String? = null,
    @SerialName("servicios_extra") val serviciosExtra: String? = null,
    val whatsapp: String? = null
){
    private val punto: List<Double>?
    get() = coordenadas
        ?.removeSurrounding("(", ")")
        ?.split(",")
        ?.mapNotNull { it.trim().toDoubleOrNull() }
        ?.takeIf { it.size == 2 }

    val longitud: Double? get() = punto?.get(0)
    val latitud: Double? get() = punto?.get(1)
}