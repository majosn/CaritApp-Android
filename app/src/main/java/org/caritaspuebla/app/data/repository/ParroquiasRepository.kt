package org.caritaspuebla.app.data.repository

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.Serializable
import org.caritaspuebla.app.data.SupabaseClient
import org.caritaspuebla.app.data.model.Parroquia
import org.caritaspuebla.app.data.model.Decanato
@Serializable
private data class IdParroquia(val id: String)

class ParroquiasRepository {

    private val db = SupabaseClient.client

    suspend fun parroquiasPorServicio(clavesServicio: List<String>): List<Parroquia> {
        // 1. Parroquias que ofrecen ese servicio
        val ids = db.from("serv_parroquia")
            .select(Columns.list("id")) {
                filter { isIn("clave", clavesServicio) }            }
            .decodeList<IdParroquia>()
            .map { it.id }
            .distinct()

        if (ids.isEmpty()) return emptyList()

        // 2. Datos de esas parroquias
        return db.from("parroquia")
            .select { filter { isIn("id", ids) } }
            .decodeList<Parroquia>()
            .sortedBy { it.nombre }
    }
    suspend fun decanatos(): List<Decanato> =
        db.from("decanato")
            .select()
            .decodeList<Decanato>()
}