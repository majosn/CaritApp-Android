package org.caritaspuebla.app.ui.viewmodel

import kotlinx.coroutines.CancellationException
import org.caritaspuebla.app.BuildConfig

import android.location.Location
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.caritaspuebla.app.data.ClavesServicio
import org.caritaspuebla.app.data.model.Decanato
import org.caritaspuebla.app.data.model.Parroquia
import org.caritaspuebla.app.data.repository.ParroquiasRepository
import org.caritaspuebla.app.ui.components.Ubicacion

class ParroquiasViewModel : ViewModel() {

    private val repo = ParroquiasRepository()
    private var servicioCargado: String? = null

    // Lista completa del servicio (sin filtros)
    private var todas: List<Ubicacion> = emptyList()
    private var posicionUsuario: Pair<Double, Double>? = null

    // Lo que ve la pantalla
    var ubicaciones by mutableStateOf<List<Ubicacion>>(emptyList()); private set
    var decanatos by mutableStateOf<List<Decanato>>(emptyList()); private set
    var decanatoSeleccionado by mutableStateOf<String?>(null); private set
    var cargando by mutableStateOf(true); private set    //
    var error by mutableStateOf<String?>(null); private set

    fun cargar(serviceId: String) {
        if (serviceId == servicioCargado) return
        servicioCargado = serviceId

        val claves = ClavesServicio.para(serviceId)
        if (claves == null) {
            error = "Este servicio aún no está disponible."
            cargando = false
            return
        }

        cargando = true
        error = null
        viewModelScope.launch {
            try {
                todas = repo.parroquiasPorServicio(claves).map { it.toUbicacion() }

                // Solo los decanatos que tienen parroquias con este servicio
                val presentes = todas.mapNotNull { it.decanato }.toSet()
                val tabla = try {
                    repo.decanatos()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    emptyList<Decanato>()
                }.associateBy { it.nombre }
                decanatos = presentes
                    .map { nombre -> tabla[nombre] ?: Decanato(nombre, null) }
                    .sortedBy { it.nombre }

                actualizarLista()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (BuildConfig.DEBUG) {
                    Log.e("ParroquiasViewModel", "Error al cargar parroquias")
                }
                error = "No pudimos cargar los centros. Revisa tu Wi-Fi o datos móviles y toca Reintentar."
                servicioCargado = null
            } finally {
                cargando = false
            }
        }
    }

    fun ordenarPorCercania(lat: Double, lng: Double) {
        posicionUsuario = lat to lng
        actualizarLista()
    }

    /** null = mostrar todos los decanatos */
    fun filtrarPorDecanato(nombre: String?) {
        decanatoSeleccionado = nombre
        actualizarLista()
    }

    private fun actualizarLista() {
        var lista = todas

        decanatoSeleccionado?.let { d ->
            lista = lista.filter { it.decanato == d }
        }

        posicionUsuario?.let { (lat, lng) ->
            lista = lista
                .map { it.conDistancia(lat, lng) }
                .sortedBy { it.distanciaKm ?: Double.MAX_VALUE }
        }

        ubicaciones = lista
    }
}

private fun Ubicacion.conDistancia(latUsuario: Double, lngUsuario: Double): Ubicacion {
    val lat = latitud
    val lng = longitud
    if (lat == null || lng == null) return copy(distanciaKm = null)
    val resultado = FloatArray(1)
    Location.distanceBetween(latUsuario, lngUsuario, lat, lng, resultado)
    return copy(distanciaKm = resultado[0] / 1000.0)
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
    longitud = longitud,
    decanato = decanato,
    whatsapp = whatsapp
)