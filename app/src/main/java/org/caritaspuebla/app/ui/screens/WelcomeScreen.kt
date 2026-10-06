package org.caritaspuebla.app.ui.screens
import org.caritaspuebla.app.ui.components.StartButton
import org.caritaspuebla.app.ui.components.OrientativeSound

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import org.caritaspuebla.app.ui.theme.CaritappTheme

@Composable
fun WelcomeScreen() {
    var soundEnabled by rememberSaveable { mutableStateOf(value = true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F7FA))
            .padding(WindowInsets.safeDrawing.asPaddingValues()),
    ) {
        OrientativeSound(
            soundEnabled = soundEnabled,
            onCheckedChange = { soundEnabled = it },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 16.dp)
        )


        //Main Card Logo
        Surface(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.90f)
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 10.dp,
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 28.dp,
                    vertical = 38.dp,
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(
                        id = R.drawable.caritas_logo,
                    ),
                    contentDescription = "Logo de caritas",
                    modifier = Modifier
                        .fillMaxWidth()
                        .size(100.dp),

                    contentScale = ContentScale.Fit

                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Ayudando hoy\nAyudando mañana",
                    fontSize = 18.sp,
                    lineHeight = 23.sp,
                    textAlign = TextAlign.Center,
                    color = Color(0xFF666666),
                )

                Spacer(modifier = Modifier.height(20.dp))

                //Button to start
                StartButton {

                }

            }
        }

        Image(
            painter = painterResource(
                id = R.drawable.mascota
            ),
            contentDescription = "idk",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 50.dp)
                .size(200.dp)
        )

    }

}


@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CaritappTheme {
        WelcomeScreen()
    }
}