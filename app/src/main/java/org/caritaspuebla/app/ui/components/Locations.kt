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


data class Ubicacion(
    val id: String,
    val nombre: String,
    val direccion: String,
    val horario: String,
    val telefono: String,
    // Puedes agregar una URL de imagen o un recurso local si deseas cambiar el logo por sucursal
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
                    color = Color.Gray
                )
            }

            // Icono de ubicación/mapa empujado completamente a la derecha gracias al weight(1f) anterior
            IconButton(onClick = { onLocationClick(ubicacion) }) {
                Icon(
                    painter = painterResource(id = R.drawable.moneyicon), // Tu logo/icono de mapa
                    contentDescription = "Ver en mapa",
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Horario y Teléfono abajo
        if (ubicacion.horario.isNotBlank()) {
            Text(text = ubicacion.horario, fontSize = 13.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
        }
        if (ubicacion.telefono.isNotBlank()) {
            Text(text = "Teléfono: ${ubicacion.telefono}", fontSize = 13.sp, color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(12.dp))
        // Línea divisora gris del final
        HorizontalDivider(color = Color.LightGray, thickness = 1.dp)
    }
}
