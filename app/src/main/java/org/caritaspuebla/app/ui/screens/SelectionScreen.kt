package org.caritaspuebla.app.ui.screens
import androidx.compose.foundation.clickable
import org.caritaspuebla.app.ui.components.SelectionButton
import org.caritaspuebla.app.ui.theme.CaritappTheme
import org.caritaspuebla.app.R
import org.caritaspuebla.app.ui.components.OrientativeSound
import org.caritaspuebla.app.ui.components.BackButton

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.caritaspuebla.app.ui.components.CallButton


data class SelectionOption(
    val text: String,
    val icon: Int,
    val color: Color
)

@Composable
fun SelectionScreen(options: List<SelectionOption>) {
    var soundEnabled by rememberSaveable { mutableStateOf(value = true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(WindowInsets.safeDrawing.asPaddingValues()),
    //BoxScope Functions that only work for box sons
    ){
        OrientativeSound(  //Parent Box decides align in BoxScope
            soundEnabled = soundEnabled,
            onCheckedChange = { soundEnabled = it },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 16.dp)
        )

        FlowRow(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.spacedBy(
                12.dp,
                Alignment.CenterHorizontally
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ){
            options.forEach { option ->
                SelectionButton(
                    option = option,
                    onClick = {
                        //Navegation
                    }
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
        ){
            BackButton(modifier = Modifier
                .padding(vertical = 100.dp, horizontal = 10.dp),
                onClick = {
                    //Navegation
                }
            )

            CallButton(modifier = Modifier
                .padding(vertical = 100.dp),
                onClick = {
                    //Navegation
                }
            )
        }
    }

}

@Preview(showBackground = true)
@Composable
fun FirstSelectionPreview() {
    CaritappTheme {
        SelectionScreen(
            options = listOf(

                SelectionOption(
                    text = "Quiero colaborar",
                    icon = R.drawable.moneyicon,
                    color = Color(0xFF1593F5)
                ),

                SelectionOption(
                    text = "Recibir ayuda",
                    icon = R.drawable.moneyicon,
                    color = Color(0xFFFF315B)
                )

            )
        )
    }
}