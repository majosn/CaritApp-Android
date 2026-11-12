package org.caritaspuebla.app.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

private fun tienePermiso(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

@SuppressLint("MissingPermission")
private fun obtenerUbicacion(
    context: Context,
    onUbicacion: (Double, Double) -> Unit,
    onError: (String) -> Unit
) {
    val cliente = LocationServices.getFusedLocationProviderClient(context)

    cliente.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .addOnSuccessListener { location ->
            if (location != null) {
                onUbicacion(location.latitude, location.longitude)
            } else {
                // Plan B: la última ubicación que conoce el teléfono
                cliente.lastLocation
                    .addOnSuccessListener { ultima ->
                        if (ultima != null) {
                            onUbicacion(ultima.latitude, ultima.longitude)
                        } else {
                            onError("No se pudo obtener tu ubicación. Revisa que la ubicación del teléfono esté activada.")
                        }
                    }
                    .addOnFailureListener {
                        onError("No se pudo obtener tu ubicación.")
                    }
            }
        }
        .addOnFailureListener {
            onError("No se pudo obtener tu ubicación.")
        }
}

/**
 * Devuelve una función que, al llamarse, pide permiso (si hace falta)
 * y entrega la latitud y longitud del usuario.
 */
@Composable
fun rememberPedirUbicacion(
    onUbicacion: (Double, Double) -> Unit,
    onError: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        if (resultado.values.any { it }) {
            obtenerUbicacion(context, onUbicacion, onError)
        } else {
            onError("Necesitamos tu ubicación para mostrarte los centros más cercanos.")
        }
    }

    return {
        if (tienePermiso(context)) {
            obtenerUbicacion(context, onUbicacion, onError)
        } else {
            launcher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
}