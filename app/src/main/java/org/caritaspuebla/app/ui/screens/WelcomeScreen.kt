
package org.caritaspuebla.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import org.caritaspuebla.app.R
import org.caritaspuebla.app.ui.components.OrientativeSound
import org.caritaspuebla.app.ui.components.StartButton
import org.caritaspuebla.app.ui.theme.CaritappTheme

@Composable
fun WelcomeScreen(
    soundEnabled: Boolean,
    onSoundChange: (Boolean) -> Unit,
    onStart: () -> Unit,
    onPrivacyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF6F7FA))
            .safeDrawingPadding()
    ) {

        OrientativeSound(
            soundEnabled = soundEnabled,
            onCheckedChange = onSoundChange,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 16.dp)
        )

        Surface(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.90f)
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 10.dp
        ) {

            Column(
                modifier = Modifier.padding(
                    horizontal = 28.dp,
                    vertical = 38.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Image(
                    painter = painterResource(
                        id = R.drawable.caritas_logo
                    ),
                    contentDescription = "Logo de Cáritas Puebla",
                    modifier = Modifier
                        .fillMaxWidth()
                        .size(100.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Ayudando hoy\nAyudando mañana",
                    fontSize = 18.sp,
                    lineHeight = 23.sp,
                    textAlign = TextAlign.Center,
                    color = Color(0xFF666666)
                )

                Spacer(Modifier.height(20.dp))

                // AppNavigation decide qué pantalla abrir.
                StartButton(
                    onClick = onStart
                )
            }
        }

        Image(
            painter = painterResource(
                id = R.drawable.mascota
            ),
            contentDescription = "Mascota de Cáritas",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 56.dp)
                .size(200.dp)
        )

        OutlinedButton(
            onClick = onPrivacyClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF384EA2)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color(0xFF384EA2)
            ),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Aviso de privacidad",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WelcomePreview() {
    CaritappTheme {
        WelcomeScreen(
            soundEnabled = true,
            onSoundChange = {},
            onStart = {},
            onPrivacyClick = {}
        )
    }
}
