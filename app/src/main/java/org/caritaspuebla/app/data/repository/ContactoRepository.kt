package org.caritaspuebla.app.data.repository

import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable
import org.caritaspuebla.app.data.SupabaseClient

@Serializable
private data class Contacto(val clave: String, val valor: String)

class ContactoRepository {

    private val db = SupabaseClient.client

    suspend fun obtener(clave: String): String? =
        db.from("contacto")
            .select { filter { eq("clave", clave) } }
            .decodeList<Contacto>()
            .firstOrNull()
            ?.valor
}