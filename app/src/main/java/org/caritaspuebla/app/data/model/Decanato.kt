package org.caritaspuebla.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Decanato(
    @SerialName("id_decanato") val nombre: String,
    val zona: String? = null
)