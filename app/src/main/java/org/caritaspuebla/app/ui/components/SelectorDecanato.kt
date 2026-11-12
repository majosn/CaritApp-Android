package org.caritaspuebla.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.caritaspuebla.app.data.model.Decanato

// Nombres de las zonas  ← CONFIRMAR con tu equipo
private fun nombreZona(clave: String): String = when (clave) {
    "ZC" -> "Zona Centro"
    "ZN" -> "Zona Norte"
    "ZO" -> "Zona Oriente"
    "ZP" -> "Zona Poniente"
    "ZS" -> "Zona Sur"
    "ZU" -> "Zona Urbana"
    ""   -> "Otros"
    else -> clave
}

@Composable
fun SelectorDecanato(
    decanatos: List<Decanato>,
    seleccionado: String?,
    onSeleccionar: (String?) -> Unit,
    onCerrar: () -> Unit
) {
    val porZona = decanatos
        .groupBy { it.zona.orEmpty() }
        .toSortedMap()

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Elige un decanato") },
        text = {
            if (decanatos.isEmpty()) {
                Text("No hay decanatos disponibles para este servicio.")
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {

                    item {
                        OpcionDecanato(
                            texto = "Todos los decanatos",
                            marcado = seleccionado == null,
                            onClick = { onSeleccionar(null) }
                        )
                    }

                    porZona.forEach { (zona, lista) ->
                        item {
                            Text(
                                text = nombreZona(zona),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF384EA2),
                                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                            )
                        }
                        items(lista) { d ->
                            OpcionDecanato(
                                texto = d.nombre,
                                marcado = d.nombre == seleccionado,
                                onClick = { onSeleccionar(d.nombre) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) { Text("Cerrar") }
        }
    )
}

@Composable
private fun OpcionDecanato(texto: String, marcado: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = marcado, onClick = onClick)
        Spacer(Modifier.width(8.dp))
        Text(text = texto, fontSize = 16.sp)
    }
}