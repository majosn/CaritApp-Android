package org.caritaspuebla.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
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
import org.caritaspuebla.app.ui.components.FooterActions
import org.caritaspuebla.app.ui.components.OrientativeSound
import org.caritaspuebla.app.ui.components.ServiceOptionCard

enum class MedicalService(val label: String) {
    CONSULTAS("Consultas"),
    ESPECIALISTAS("Especialistas"),
    REHABILITACION("Rehabilitación"),
    ESTUDIOS("Estudios")
}

@Composable
fun MedicalServicesScreen(
    soundEnabled: Boolean,
    onSoundChange: (Boolean) -> Unit,
    onServiceClick: (MedicalService) -> Unit,
    onBack: () -> Unit,
    onCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .safeDrawingPadding()
            .imePadding()
            .padding(horizontal = 26.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OrientativeSound(
            soundEnabled = soundEnabled,
            onCheckedChange = onSoundChange,
            modifier = Modifier.align(Alignment.End)
        )

        Spacer(Modifier.height(40.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            MedicalService.values().forEach { service ->
                val color = when (service) {
                    MedicalService.CONSULTAS -> Color(0xFFFFCC00)
                    MedicalService.ESPECIALISTAS -> Color(0xFF2FC653)
                    MedicalService.REHABILITACION -> Color(0xFF00C1CC)
                    MedicalService.ESTUDIOS -> Color(0xFF6154F5)
                }
                ServiceOptionCard(
                    label = service.label,
                    color = color,
                    onClick = { onServiceClick(service) }
                )
                Spacer(Modifier.height(22.dp))
            }
        }

        Spacer(Modifier.height(12.dp))
        FooterActions(onBack = onBack, onCall = onCall)
    }
}

@Preview(showBackground = true)
@Composable
private fun MedicalServicesPreview() {
    var sound by rememberSaveable { mutableStateOf(true) }
    MedicalServicesScreen(
        soundEnabled = sound,
        onSoundChange = { sound = it },
        onServiceClick = {},
        onBack = {},
        onCall = {}
    )
}
