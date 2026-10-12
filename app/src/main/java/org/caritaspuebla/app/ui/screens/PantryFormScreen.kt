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

data class PantryRequest(
    val fullName: String,
    val phone: String,
    val familyMembers: Int,
    val heightsAndWeights: String
)

@Composable
fun PantryFormScreen(
    onBack: () -> Unit,
    onCall: () -> Unit,
    onSubmit: (PantryRequest) -> Unit,
    modifier: Modifier = Modifier
) {
    var fullName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var members by rememberSaveable { mutableStateOf("") }
    var heightsAndWeights by rememberSaveable { mutableStateOf("") }

    val memberCount = members.toIntOrNull()
    val isValid = fullName.isNotBlank() && phone.length == 10 &&
        memberCount != null && memberCount > 0 && heightsAndWeights.isNotBlank()

    FormScaffold(
        title = "Despensas",
        titleColor = Color(0xFFFFCC00),
        onBack = onBack,
        onCall = onCall,
        onSubmit = {
            if (isValid) {
                onSubmit(
                    PantryRequest(fullName.trim(), phone, memberCount!!, heightsAndWeights.trim())
                )
            }
        },
        submitEnabled = isValid,
        modifier = modifier
    ) {
        FormField(label = "Nombre completo:", value = fullName, onValueChange = { fullName = it })
        Spacer(Modifier.height(12.dp))
        FormField(
            label = "Teléfono:",
            value = phone,
            onValueChange = { phone = it.filter(Char::isDigit).take(10) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        Spacer(Modifier.height(12.dp))
        FormField(
            label = "Número de integrantes de la familia:",
            value = members,
            onValueChange = { members = it.filter(Char::isDigit).take(3) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(Modifier.height(12.dp))
        FormField(
            label = "Talla y peso de cada uno:",
            value = heightsAndWeights,
            onValueChange = { heightsAndWeights = it },
            multiline = true
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PantryFormPreview() {
    PantryFormScreen(onBack = {}, onCall = {}, onSubmit = {})
}
