package org.caritaspuebla.app.ui.voz

import android.content.Context
import android.speech.tts.TextToSpeech
import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import java.util.Locale
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable

private const val ESPERA_INACTIVIDAD_MS = 25_000L
private const val MAX_REPETICIONES = 2

// -----------------------------------------------------
// Motor de voz
// -----------------------------------------------------

class Narrador(context: Context) : TextToSpeech.OnInitListener {

    private val tts = TextToSpeech(context.applicationContext, this)
    private var listo = false
    private var pendiente: Pair<String, Any>? = null
    private var pantallaActual: Any? = null
    private var cerrado = false

    var enPrimerPlano by mutableStateOf(false)
        private set

    fun actualizarPrimerPlano(activo: Boolean) {
        if (cerrado) return
        enPrimerPlano = activo
        if (!activo) {
            pendiente = null
            pantallaActual = null
            if (listo) tts.stop()
        }
    }

    override fun onInit(status: Int) {
        if (cerrado || status != TextToSpeech.SUCCESS) return

        val resultado = tts.setLanguage(Locale.forLanguageTag("es-MX"))
        if (resultado == TextToSpeech.LANG_MISSING_DATA ||
            resultado == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            tts.setLanguage(Locale.forLanguageTag("es"))
        }
        tts.setSpeechRate(0.95f)

        listo = true
        pendiente?.let { (texto, pantalla) -> hablar(texto, pantalla) }
        pendiente = null
    }

    fun hablar(texto: String, pantalla: Any) {
        if (!enPrimerPlano || cerrado) return
        pantallaActual = pantalla
        if (!listo) {
            pendiente = texto to pantalla
            return
        }
        tts.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "narrador")
    }

    /** Solo se calla si lo que está sonando es de esa pantalla. */
    fun detener(pantalla: Any) {
        if (pantallaActual != pantalla) return
        pantallaActual = null
        pendiente = null
        if (listo) tts.stop()
    }

    fun cerrar() {
        cerrado = true
        enPrimerPlano = false
        pendiente = null
        pantallaActual = null
        listo = false
        tts.stop()
        tts.shutdown()
    }
}

@Composable
fun rememberNarrador(): Narrador {
    val context = LocalContext.current
    val narrador = remember { Narrador(context) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    DisposableEffect(narrador, lifecycle) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> narrador.actualizarPrimerPlano(true)
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP,
                Lifecycle.Event.ON_DESTROY -> narrador.actualizarPrimerPlano(false)
                else -> Unit
            }
        }
        lifecycle.addObserver(observador)
        narrador.actualizarPrimerPlano(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
        onDispose {
            lifecycle.removeObserver(observador)
            narrador.actualizarPrimerPlano(false)
        }
    }
    DisposableEffect(narrador) {
        onDispose { narrador.cerrar() }
    }
    return narrador
}

// -----------------------------------------------------
// Estado compartido entre pantallas
// -----------------------------------------------------

class EstadoNarracion(
    val narrador: Narrador?,
    val activo: Boolean,
    val ultimoToque: Long
)

val LocalNarracion = compositionLocalOf { EstadoNarracion(null, false, 0L) }

private fun lectorDePantallaActivo(context: Context): Boolean {
    val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
    return am.isEnabled && am.isTouchExplorationEnabled
}

// -----------------------------------------------------
// Se pone al inicio de cada pantalla
// -----------------------------------------------------

/**
 * Lee [texto] al entrar a la pantalla.
 * Si [repetir] es true y no hay toques, lo repite y luego da un recordatorio.
 * Si [texto] es null, no dice nada (por ejemplo, mientras carga).
 */
@Composable
fun NarracionPantalla(
    texto: String?,
    repetir: Boolean = true,
    textoSiCambia: String? = null
) {
    val estado = LocalNarracion.current
    val narrador = estado.narrador ?: return
    val context = LocalContext.current
    val pantalla = remember { Any() }

    // Se conservan al ir a otra pantalla y regresar con Volver
    var yaNarrado by rememberSaveable { mutableStateOf(false) }
    var ultimoTexto by rememberSaveable { mutableStateOf<String?>(null) }

    val habilitado = estado.activo && narrador.enPrimerPlano && texto != null && !lectorDePantallaActivo(context)
    var repeticiones by remember(texto) { mutableIntStateOf(0) }

    // Primera vez: texto completo. Después: solo si cambió el contenido.
    LaunchedEffect(texto, habilitado) {
        if (!habilitado || texto == null) {
            narrador.detener(pantalla)
            return@LaunchedEffect
        }
        when {
            !yaNarrado -> {
                narrador.hablar(texto, pantalla)
                yaNarrado = true
                ultimoTexto = texto
            }
            texto != ultimoTexto -> {
                textoSiCambia?.let { narrador.hablar(it, pantalla) }
                ultimoTexto = texto
            }
        }
    }

    // Repetición por inactividad: se reinicia con cada toque
    LaunchedEffect(texto, habilitado, estado.ultimoToque) {
        if (!habilitado || !repetir || texto == null) return@LaunchedEffect
        while (repeticiones < MAX_REPETICIONES) {
            delay(ESPERA_INACTIVIDAD_MS)
            narrador.hablar(
                if (repeticiones == 0) texto else Guion.RECORDATORIO,
                pantalla
            )
            repeticiones++
        }
    }

    // Al salir de la pantalla
    DisposableEffect(Unit) {
        onDispose { narrador.detener(pantalla) }
    }
}