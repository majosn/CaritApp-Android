package org.caritaspuebla.app.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.caritaspuebla.app.data.ClavesServicio
import org.caritaspuebla.app.data.model.Parroquia
import org.caritaspuebla.app.data.repository.ParroquiasRepository
import org.caritaspuebla.app.ui.components.Ubicacion
import android.location.Location

class ParroquiasViewModel : ViewModel() {

    private val repo = ParroquiasRepository()
    private var servicioCargado: String? = null

    var ubicaciones by mutableStateOf<List<Ubicacion>>(emptyList()); private set
    var cargando by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set

    fun cargar(serviceId: String) {
        if (serviceId == servicioCargado) return
        servicioCargado = serviceId

        val clave = ClavesServicio.para(serviceId)
        if (clave == null) {
            error = "Este servicio aún no está disponible."
            return
        }

        viewModelScope.launch {
            cargando = true
            error = null
            try {
                ubicaciones = repo.parroquiasPorServicio(clave).map { it.toUbicacion() }
            } catch (e: Exception) {
                Log.e("ParroquiasViewModel", "Error al cargar parroquias", e)
                error = "No se pudieron cargar los centros. Revisa tu conexión a internet."
                servicioCargado = null
            } finally {
                cargando = false
            }
        }
    }
    fun ordenarPorCercania(latUsuario: Double, lngUsuario: Double) {
        ubicaciones = ubicaciones
            .map { u ->
                val lat = u.latitud
                val lng = u.longitud
                val km = if (lat != null && lng != null) {
                    val resultado = FloatArray(1)
                    Location.distanceBetween(latUsuario, lngUsuario, lat, lng, resultado)
                    resultado[0] / 1000.0
                } else null
                u.copy(distanciaKm = km)
            }
            .sortedBy { it.distanciaKm ?: Double.MAX_VALUE }   // sin coordenadas, al final
    }
}

private fun Parroquia.toUbicacion() = Ubicacion(
    id = id,
    nombre = nombre ?: "Parroquia",
    direccion = direccion.orEmpty(),
    horario = "",
    telefono = listOfNotNull(telefono1, telefono2)
        .filter { it.isNotBlank() }
        .joinToString(" / "),
    latitud = latitud,
    longitud = longitud
)