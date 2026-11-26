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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.caritaspuebla.app.ui.components.FormField
import org.caritaspuebla.app.ui.components.FormScaffold

data class CollaborationData(val concept: String, val quantity: String)

@Composable
fun CollaborationScreen(
    onBack: () -> Unit,
    onCall: () -> Unit,
    onSubmit: (CollaborationData) -> Unit,
    modifier: Modifier = Modifier
) {
    var concept by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("") }

    val cantidadNormalizada = quantity.trim().replace(',', '.')
    val validQuantity = cantidadNormalizada.length <= 20 &&
        cantidadNormalizada.matches(Regex("[0-9]+(?:[.][0-9]+)?")) &&
        (cantidadNormalizada.toDoubleOrNull()?.let { it.isFinite() && it > 0 } == true)
    val isValid = concept.isNotBlank() && validQuantity
    val validationMessage = when {
        concept.isBlank() -> "Escribe qué deseas donar."
        !validQuantity -> "Escribe una cantidad mayor que cero."
        else -> null
    }

    FormScaffold(
        title = "Colaboraciones",
        titleColor = Color(0xFF008CFA),
        onBack = onBack,
        onCall = onCall,
        onSubmit = {
            if (isValid) onSubmit(CollaborationData(concept.trim(), cantidadNormalizada))
        },
        submitEnabled = isValid,
        modifier = modifier,
        validationMessage = validationMessage
    ) {
        FormField(
            label = "Concepto:",
            value = concept,
            onValueChange = { concept = it },
            helperText = "Ejemplo: ropa, alimentos o cobijas."
        )
        Spacer(Modifier.height(16.dp))
        FormField(
            label = "Cantidad:",
            value = quantity,
            onValueChange = { quantity = it },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            helperText = "Ejemplo: 5 o 2.5. No uses separadores de miles."
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CollaborationPreview() {
    CollaborationScreen(onBack = {}, onCall = {}, onSubmit = {})
}
