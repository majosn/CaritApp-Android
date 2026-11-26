package org.caritaspuebla.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

fun colorTextoSobre(fondo: Color): Color {
    return if (fondo.luminance() >= 0.179f) {
        Color.Black
    } else {
        Color.White
    }
}

