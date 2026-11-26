package org.caritaspuebla.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PrivacyNoticeDialog(onClose: () -> Unit) {
    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onClose,
        title = {
            Text("Aviso de privacidad", fontSize = 22.sp)
        },
        text = {
            Column {
                // La guía queda visible fuera del área que se desplaza.
                if (scrollState.canScrollForward) {
                    Text(
                        text = "Desliza hacia arriba para leer el resto.",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF24517A),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .heightIn(max = 320.dp)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Usamos los datos de tus formularios para preparar tus solicitudes. No se guardan en nuestra base de datos.",
                        fontSize = 16.sp
                    )
                    Text(
                        "Usamos tu ubicación, si das permiso, para encontrar centros cercanos.",
                        fontSize = 16.sp
                    )
                    Text(
                        "Al abrir WhatsApp, los datos pasan a ese servicio externo. Revisa el mensaje y a quién lo envías.",
                        fontSize = 16.sp
                    )
                    Text(
                        "Si tienes dudas sobre tus datos, comunícate con Cáritas Puebla.",
                        fontSize = 16.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onClose,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Continuar", fontSize = 16.sp)
            }
        }
    )
}
