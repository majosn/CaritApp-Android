package org.caritaspuebla.app.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Abre WhatsApp con el mensaje ya escrito. Si no está instalado, abre el navegador. */
fun abrirWhatsApp(context: Context, numero: String, mensaje: String) {
    var digitos = numero.filter { it.isDigit() }
    if (digitos.length == 10) digitos = "52$digitos"   // lada de México

    val uri = Uri.parse("https://wa.me/$digitos?text=" + Uri.encode(mensaje))

    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show()
    }
}

/** Ventana para elegir a qué parroquia se envía la solicitud. */
@Composable
fun SelectorParroquiaEnvio(
    parroquias: List<Ubicacion>,
    onSeleccionar: (Ubicacion) -> Unit,
    onCerrar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("¿A qué parroquia quieres enviar tu solicitud?") },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                items(parroquias) { p ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSeleccionar(p) }
                            .padding(vertical = 12.dp)
                    ) {
                        Text(text = p.nombre, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        if (p.direccion.isNotBlank()) {
                            Text(text = p.direccion, fontSize = 13.sp, color = Color.Gray)
                        }
                        if (p.whatsapp.isNullOrBlank()) {
                            Text(
                                text = "Se enviará a Cáritas Puebla",
                                fontSize = 12.sp,
                                color = Color(0xFF384EA2)
                            )
                        }
                    }
                    HorizontalDivider(color = Color.LightGray)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCerrar) { Text("Cancelar") }
        }
    )
}