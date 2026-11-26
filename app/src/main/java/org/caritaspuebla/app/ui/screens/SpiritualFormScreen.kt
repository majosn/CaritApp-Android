package org.caritaspuebla.app.ui.screens

import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.caritaspuebla.app.ui.components.FormField
import org.caritaspuebla.app.ui.components.FormScaffold

data class SpiritualRequest(
    val fullName: String,
    val phone: String,
    val supportType: String = "Apoyo espiritual general"
)

@Composable
fun SpiritualFormScreen(
    onBack: () -> Unit,
    onCall: () -> Unit,
    onSubmit: (SpiritualRequest) -> Unit,
    modifier: Modifier = Modifier
) {

    var fullName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }

    val supportOptions = listOf(
        "Apoyo espiritual general",
        "Oración por las ánimas",
        "Contacto directo",
        "Solicitud de misa",
        "Velas expiatorias",
        "Novenas",
        "Otro"
    )

    var supportType by rememberSaveable {
        mutableStateOf(supportOptions.first())
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    val isValid = fullName.isNotBlank() &&
            phone.length == 10

    val validationMessage = when {
        fullName.isBlank() -> "Escribe tu nombre completo."
        phone.length != 10 -> "Escribe los 10 números de tu teléfono."
        else -> null
    }

    FormScaffold(
        title = "Espiritual",
        titleColor = Color(0xFFD22BDC),
        onBack = onBack,
        onCall = onCall,

        onSubmit = {
            if (isValid) {
                onSubmit(
                    SpiritualRequest(
                        fullName = fullName.trim(),
                        phone = phone,
                        supportType = supportType
                    )
                )
            }
        },

        submitEnabled = isValid,
        modifier = modifier,
        validationMessage = validationMessage

    ) {
        FormField(
            label = "Nombre completo:",
            value = fullName,
            onValueChange = { fullName = it }
        )


        Spacer(Modifier.height(20.dp))

        Text(
            text = "Tipo de apoyo (opcional):",
            fontSize = 15.sp,
            color = Color(0xFF282828)
        )

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(supportType)
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = {
                    expanded = false
                }
            ) {

                supportOptions.forEach { option ->

                    DropdownMenuItem(
                        text = {
                            Text(option)
                        },

                        onClick = {
                            supportType = option
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = "La disponibilidad del servicio se confirmará con Cáritas.",
            fontSize = 13.sp,
            color = Color.DarkGray
        )


        Spacer(Modifier.height(20.dp))

        FormField(
            label = "Teléfono:",
            value = phone,
            onValueChange = {
                phone = it.filter { c ->
                    c in '0'..'9'
                }.take(10)
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),
            helperText = "10 números, sin espacios."
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SpiritualFormPreview() {
    SpiritualFormScreen(
        onBack = {},
        onCall = {},
        onSubmit = {}
    )
}
