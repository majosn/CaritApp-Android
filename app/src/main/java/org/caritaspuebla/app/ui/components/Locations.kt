package org.caritaspuebla.app.ui.components

import org.caritaspuebla.app.R

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.net.toUri


data class Ubicacion(
    val id: String,
    val nombre: String,
    val direccion: String,
    val horario: String,
    val telefono: String,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val distanciaKm: Double? = null,
    val decanato: String? = null,
    val whatsapp: String? = null,
    val logoRes: Int? = null
)


@Composable
fun UbicacionItem(ubicacion: Ubicacion, onLocationClick: (Ubicacion) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        // Fila principal para el texto de arriba y el botón de mapa
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Columna para los textos de la izquierda
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ubicacion.nombre,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = ubicacion.direccion,
                    fontSize = 14.sp,
                    color = Color(0xFF555555)
                )
                ubicacion.distanciaKm?.let { km ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "A ${"%.1f".format(km)} km",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF145A96)
                    )
                }
            }

            // Icono de ubicación/mapa empujado completamente a la derecha gracias al weight(1f) anterior
            IconButton(onClick = { onLocationClick(ubicacion) }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_ubicacion), // Tu logo/icono de mapa
                    contentDescription = "Ver en mapa",
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Horario y Teléfono abajo
        if (ubicacion.horario.isNotBlank()) {
            Text(text = ubicacion.horario, fontSize = 13.sp, color = Color(0xFF555555))
            Spacer(modifier = Modifier.height(4.dp))
        }
        if (ubicacion.telefono.isNotBlank()) {
            Text(text = "Teléfono: ${ubicacion.telefono}", fontSize = 13.sp, color = Color(0xFF555555))
        }

        Spacer(modifier = Modifier.height(12.dp))
        // Línea divisora gris del final
        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)
    }
}

fun abrirEnMapa(context: Context, ubicacion: Ubicacion) {
    // Si hay coordenadas las usa; si no, busca por nombre y dirección
    val consulta = if (ubicacion.latitud != null && ubicacion.longitud != null) {
        "${ubicacion.latitud},${ubicacion.longitud}"
    } else {
        "${ubicacion.nombre}, ${ubicacion.direccion}, Puebla"
    }

    val uri = ("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(consulta)).toUri()

    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No se encontró una app de mapas", Toast.LENGTH_SHORT).show()
    }
}
