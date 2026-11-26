package org.caritaspuebla.app.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.caritaspuebla.app.ui.components.FormField
import org.caritaspuebla.app.ui.components.FormScaffold

data class AppointmentRequest(
    val service: String,
    val fullName: String,
    val curp: String,
    val age: Int,
    val phone: String
)

/** Misma pantalla de agendar para Consultas, Estudios, etc. */
@Composable
fun AppointmentScreen(
    service: String,
    onBack: () -> Unit,
    onCall: () -> Unit,
    onSubmit: (AppointmentRequest) -> Unit,
    modifier: Modifier = Modifier
) {
    var fullName by rememberSaveable { mutableStateOf("") }
    var curp by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }

    val parsedAge = age.toIntOrNull()
    val isValid = fullName.isNotBlank() && curp.length == 18 &&
        parsedAge != null && parsedAge in 1..120 && phone.length == 10

    val validationMessage = when {
        fullName.isBlank() -> "Escribe tu nombre completo."
        curp.length != 18 -> "Escribe los 18 caracteres de tu CURP."
        parsedAge == null || parsedAge !in 1..120 -> "Escribe una edad de 1 a 120 años."
        phone.length != 10 -> "Escribe los 10 números de tu teléfono."
        else -> null
    }

    FormScaffold(
        title = "Agendar",
        titleColor = Color(0xFF6253F4),
        onBack = onBack,
        onCall = onCall,
        onSubmit = {
            if (isValid) {
                onSubmit(AppointmentRequest(service, fullName.trim(), curp, parsedAge!!, phone))
            }
        },
        submitEnabled = isValid,
        modifier = modifier,
        validationMessage = validationMessage
    ) {
        FormField(label = "Nombre completo:", value = fullName, onValueChange = { fullName = it })
        Spacer(Modifier.height(20.dp))
        FormField(
            label = "CURP:",
            value = curp,
            onValueChange = { newValue ->
                curp = newValue.filter(Char::isLetterOrDigit).uppercase().take(18)
            },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            helperText = "18 letras y números de tu CURP, sin espacios."
        )
        Spacer(Modifier.height(20.dp))
        FormField(
            label = "Edad:",
            value = age,
            onValueChange = { age = it.filter(Char::isDigit).take(3) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            helperText = "Edad en años cumplidos."
        )
        Spacer(Modifier.height(20.dp))
        FormField(
            label = "Teléfono:",
            value = phone,
            onValueChange = { phone = it.filter(Char::isDigit).take(10) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            helperText = "10 números, sin espacios."
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppointmentPreview() {
    AppointmentScreen(service = "Consultas", onBack = {}, onCall = {}, onSubmit = {})
}
