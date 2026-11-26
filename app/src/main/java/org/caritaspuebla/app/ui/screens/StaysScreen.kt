
package org.caritaspuebla.app.ui.screens

import androidx.compose.material3.Button

import org.caritaspuebla.app.ui.theme.colorTextoSobre

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.caritaspuebla.app.ui.components.FooterActions
import org.caritaspuebla.app.ui.components.Ubicacion
import org.caritaspuebla.app.ui.components.UbicacionItem
import org.caritaspuebla.app.ui.components.abrirEnMapa

@Composable
fun StaysScreen(
    estancias: List<Ubicacion>,
    cargando: Boolean,
    error: String?,
    onBack: () -> Unit,
    onCall: () -> Unit,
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

        // Encabezado principal
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 14.dp,
                    vertical = 12.dp
                ),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFFFF315B),
            shadowElevation = 3.dp
        ) {

            Box(
                modifier = Modifier.heightIn(min = 65.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Estancias",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    fontSize = 25.sp,
                    color = colorTextoSobre(Color(0xFFFF315B)),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Contenido de la pantalla
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // Sección de asilos
            StaySection(
                title = "Asilos",
                color = Color(0xFF6154F5),
                ubicaciones = emptyList(),
                cargando = false,
                error = null,
                emptyMessage = "Información no disponible por el momento. Contacta a Cáritas para más información."
            )

            // Sección de estancias infantiles
            StaySection(
                title = "Estancias infantiles",
                color = Color(0xFFD22BDC),
                ubicaciones = estancias,
                cargando = cargando,
                error = error,
                onReintentar = onReintentar
            )
        }

        Spacer(Modifier.height(16.dp))

        // Botones inferiores
        FooterActions(
            onBack = onBack,
            onCall = onCall
        )
    }
}

@Composable
private fun StaySection(
    title: String,
    color: Color,
    ubicaciones: List<Ubicacion>,
    cargando: Boolean,
    error: String?,
    emptyMessage: String =
        "Por ahora no hay centros disponibles.",
    onReintentar: (() -> Unit)? = null
) {

    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 3.dp
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            // Encabezado de la sección
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = color
            ) {

                Text(
                    text = title,
                    modifier = Modifier.padding(10.dp),
                    color = colorTextoSobre(color),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(12.dp))

            when {

                cargando -> {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                error != null -> {

                    Text(
                        text = error,
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
                    if (onReintentar != null) {
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onReintentar) { Text("Reintentar") }
                    }
                }

                ubicaciones.isEmpty() -> {

                    Text(
                        text = emptyMessage,
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
                }

                else -> {

                    ubicaciones.forEach { ubicacion ->

                        UbicacionItem(
                            ubicacion = ubicacion,
                            onLocationClick = { item ->
                                abrirEnMapa(context, item)
                            }
                        )
                    }
                }
            }
        }
    }
}

