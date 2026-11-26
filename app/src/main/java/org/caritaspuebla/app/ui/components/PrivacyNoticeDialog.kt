
package org.caritaspuebla.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PrivacyNoticeDialog(
    onClose: () -> Unit
) {
    AlertDialog(

        onDismissRequest = onClose,

        title = {
            Text(
                text = "Aviso de privacidad",
                fontSize = 22.sp
            )
        },

        text = {

            Column(
                modifier = Modifier
                    .heightIn(max = 350.dp)
                    .verticalScroll(rememberScrollState()),

                verticalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {

                Text(
                    text = "CaritApp facilita el acceso a los servicios de Cáritas Puebla.",
                    fontSize = 16.sp
                )

                Text(
                    text = "Los datos que ingreses en los formularios se utilizan para preparar tus solicitudes de atención.",
                    fontSize = 16.sp
                )

                Text(
                    text = "Los formularios no están diseñados para guardar tus datos personales en nuestra base de datos.",
                    fontSize = 16.sp
                )

                Text(
                    text = "La ubicación del dispositivo se utiliza para ayudarte a encontrar centros cercanos cuando autorizas el permiso correspondiente.",
                    fontSize = 16.sp
                )

                Text(
                    text = "Al abrir WhatsApp, los datos de tu solicitud se transfieren a un servicio externo. Revisa el mensaje y su destinatario antes de enviarlo.",
                    fontSize = 16.sp
                )

                Text(
                    text = "Para conocer más sobre el tratamiento de tus datos personales, comunícate con Cáritas Puebla.",
                    fontSize = 16.sp
                )
            }
        },

        confirmButton = {

            Button(
                onClick = onClose,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    text = "Continuar",
                    fontSize = 16.sp
                )
            }
        }
    )
}
