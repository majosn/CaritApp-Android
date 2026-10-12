
package org.caritaspuebla.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

import org.caritaspuebla.app.R
import org.caritaspuebla.app.ui.components.FooterActions
import org.caritaspuebla.app.ui.components.OrientativeSound
import org.caritaspuebla.app.ui.components.SelectionButton
import org.caritaspuebla.app.ui.theme.CaritappTheme

data class SelectionOption(
    val text: String,
    val icon: Int,
    val color: Color,
    val id: String = text
)

@Composable
fun SelectionScreen(
    options: List<SelectionOption>,
    soundEnabled: Boolean,
    onSoundChange: (Boolean) -> Unit,
    onOptionClick: (SelectionOption) -> Unit,
    onBack: () -> Unit,
    onCall: () -> Unit,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF6F7FA))
            .safeDrawingPadding()
    ) {

        // Componente existente de sonido
        OrientativeSound(
            soundEnabled = soundEnabled,
            onCheckedChange = onSoundChange,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 12.dp, end = 16.dp)
        )

        // Menú dinámico de selección
        FlowRow(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 600.dp)
                .padding(
                    horizontal = 10.dp,
                    vertical = 70.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(
                12.dp,
                Alignment.CenterHorizontally
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            options.forEach { option ->

                SelectionButton(
                    option = option,
                    onClick = {
                        onOptionClick(option)
                    }
                )
            }
        }

        // Usa tus botones originales
        FooterActions(
            onBack = onBack,
            onCall = onCall,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        )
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
            ),
            soundEnabled = true,
            onSoundChange = {},
            onOptionClick = {},
            onBack = {},
            onCall = {}
        )
    }
}
