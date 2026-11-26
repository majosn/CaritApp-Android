package org.caritaspuebla.app.ui.screens

import org.caritaspuebla.app.ui.theme.colorTextoSobre

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.caritaspuebla.app.ui.components.CloseToMe
import org.caritaspuebla.app.ui.components.FooterActions
import org.caritaspuebla.app.ui.components.ListaUbicacionesScreen
import org.caritaspuebla.app.ui.components.OtherLocation
import org.caritaspuebla.app.ui.components.PrimaryActionButton
import org.caritaspuebla.app.ui.components.Ubicacion
import org.caritaspuebla.app.ui.theme.CaritappTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
data class LocationOption(
    val text: String,
    val color: Color
)

@Composable
fun LocationScreen(
    options: LocationOption,
    ubicaciones: List<Ubicacion>,
    onBack: () -> Unit,
    onCall: () -> Unit,
    onNearMe: () -> Unit,
    onOtherLocation: () -> Unit,
    requestActionLabel: String? = null,
    onRequest: (() -> Unit)? = null,
    cargando: Boolean = false,
    error: String? = null,
    filtroDecanato: String? = null,
    onQuitarFiltro: () -> Unit = {},
    modifier: Modifier = Modifier,
    onReintentar: (() -> Unit)? = null
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .safeDrawingPadding()
            .padding(
                horizontal = 16.dp,
                vertical = 12.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Título del servicio
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 14.dp,
                    vertical = 12.dp
                ),
            shape = RoundedCornerShape(22.dp),
            color = options.color,
            shadowElevation = 3.dp
        ) {

            Box(
                modifier = Modifier.heightIn(min = 65.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = options.text,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 25.sp,
                    color = colorTextoSobre(options.color)
                )
            }
        }

        // Botones para consultar ubicaciones
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            CloseToMe(
                onClick = onNearMe
            )

            OtherLocation(
                onClick = onOtherLocation
            )
        }
        if (filtroDecanato != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Decanato: $filtroDecanato",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
                TextButton(onClick = onQuitarFiltro) {
                    Text("Ver todos")
                }
            }
        }
        // Lista de ubicaciones
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            when {
                cargando -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                error != null -> MensajeLista(error, onReintentar)

                ubicaciones.isEmpty() -> MensajeLista(
                    if (filtroDecanato != null) "No hay centros en este decanato."
                    else "Por ahora no hay centros que ofrezcan este servicio."
                )

                else -> ListaUbicacionesScreen(
                    listaDeUbicaciones = ubicaciones
                )
            }
        }

        // Botón opcional: Solicitar / Agendar
        if (
            requestActionLabel != null &&
            onRequest != null
        ) {

            PrimaryActionButton(
                text = requestActionLabel,
                onClick = onRequest,
                enabled = !cargando && error == null,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(Modifier.height(10.dp))
        }

        // Botones Volver y Llamar
        FooterActions(
            onBack = onBack,
            onCall = onCall
        )
    }
}
@Composable
private fun MensajeLista(texto: String, onReintentar: (() -> Unit)? = null) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = texto,
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                color = Color.DarkGray
            )
            if (onReintentar != null) {
                Spacer(Modifier.height(12.dp))
                PrimaryActionButton(text = "Reintentar", onClick = onReintentar)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LocationPreview() {

    CaritappTheme {
        LocationScreen(
            options = LocationOption(
                text = "Despensas",
                color = Color(0xFFFFCC00)
            ),
            ubicaciones = emptyList(),
            onBack = {},
            onCall = {},
            onNearMe = {},
            onOtherLocation = {},
            requestActionLabel = "Solicitar",
            onRequest = {}
        )
    }
}
