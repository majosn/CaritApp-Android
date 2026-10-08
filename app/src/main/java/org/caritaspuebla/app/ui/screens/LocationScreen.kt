package org.caritaspuebla.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.caritaspuebla.app.ui.components.CloseToMe
import org.caritaspuebla.app.ui.components.ListaUbicacionesScreen
import org.caritaspuebla.app.ui.components.OtherLocation
import org.caritaspuebla.app.ui.components.Ubicacion
import org.caritaspuebla.app.ui.theme.CaritappTheme

data class LocationOption(
    val text: String,
    val color: Color,
)

@Composable
fun LocationScreen(options: LocationOption, ubicaciones: List<Ubicacion>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(WindowInsets.safeDrawing.asPaddingValues())
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.CenterHorizontally)
                .padding(top = 40.dp, end = 30.dp, start = 30.dp),
            shape = RoundedCornerShape(25.dp),
            color = options.color
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = options.text,
                    textAlign = TextAlign.Center,
                    fontSize = 35.sp,
                    color = Color(0xFFFFFFFF),
                )
            }
        }
        Row(
            modifier = Modifier
                .padding(start = 30.dp, end = 30.dp, top = 20.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CloseToMe(
                onClick = {
                    // Navigation
                },
                modifier = Modifier
            )

            OtherLocation(
                onClick = {
                    // Navigation
                },
                modifier = Modifier
            )
        }

        ListaUbicacionesScreen(ubicaciones)
    }
}

@Preview(showBackground = true)
@Composable
fun MapsLocations() {
    CaritappTheme {
        LocationScreen(
            LocationOption(
                text = "Comedor Palafox",
                color = Color(0xFFFF315B),
            ),
            ubicaciones = listOf(
                Ubicacion(
                    id = "1",
                    nombre = "Comedor Palafox",
                    direccion = "Calle Palafox #123, Centro, Puebla",
                    horario = "Lunes a Viernes 9:00 - 15:00 hrs",
                    telefono = "222 123 4567"
                ),
                Ubicacion(
                    id = "2",
                    nombre = "Centro de Acopio Xilotzingo",
                    direccion = "Av. San Claudio #456, Xilotzingo, Puebla",
                    horario = "Lunes a Sábado 8:00 - 18:00 hrs",
                    telefono = "222 987 6543"
                )
            )
        )
    }
}
