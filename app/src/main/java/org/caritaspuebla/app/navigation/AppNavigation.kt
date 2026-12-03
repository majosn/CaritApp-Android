package org.caritaspuebla.app.navigation

import org.caritaspuebla.app.ui.components.PrivacyNoticeDialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import org.caritaspuebla.app.R
import org.caritaspuebla.app.ui.screens.*

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import androidx.lifecycle.viewmodel.compose.viewModel
import org.caritaspuebla.app.ui.viewmodel.ParroquiasViewModel
import org.caritaspuebla.app.ui.components.rememberPedirUbicacion

import androidx.compose.runtime.remember
import org.caritaspuebla.app.ui.components.SelectorDecanato

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import org.caritaspuebla.app.ui.voz.EstadoNarracion
import org.caritaspuebla.app.ui.voz.Guion
import org.caritaspuebla.app.ui.voz.LocalNarracion
import org.caritaspuebla.app.ui.voz.NarracionPantalla
import org.caritaspuebla.app.ui.voz.rememberNarrador

import android.net.Uri
import org.caritaspuebla.app.data.repository.ContactoRepository

import androidx.navigation.NavHostController
import org.caritaspuebla.app.ui.components.SelectorParroquiaEnvio
import org.caritaspuebla.app.ui.components.Ubicacion
import org.caritaspuebla.app.ui.components.abrirWhatsApp

// -----------------------------------------------------
// 1. RUTAS DE LA APLICACIÓN
// -----------------------------------------------------

private object Routes {

    const val WELCOME = "welcome"
    const val INITIAL_SELECTION = "seleccion_inicial"

    const val HELP_CATEGORIES = "categorias_ayuda"
    const val HEALTH_CATEGORIES = "categorias_salud"
    const val FOOD_CATEGORIES = "categorias_alimento"

    const val PHYSICAL_CATEGORIES = "categorias_fisicas"
    const val MEDICAL_SERVICES = "servicios_medicos"

    const val COLLABORATION_CATEGORIES = "categorias_colaboracion"
    const val COLLABORATION = "formulario_colaboracion"
    const val PANTRY_FORM = "formulario_despensa"

    const val SPIRITUAL_FORM = "formulario_espiritual"

    const val LOCATION = "ubicaciones/{serviceId}"
    const val APPOINTMENT = "agendar/{serviceId}"
    const val COMMUNITY_CATEGORIES = "categorias_comunidad"


    const val STAYS_SCREEN = "pantalla_estancias"
    fun location(serviceId: String): String {
        return "ubicaciones/$serviceId"
    }

    fun appointment(serviceId: String): String {
        return "agendar/$serviceId"
    }
}

// -----------------------------------------------------
// 2. IDENTIFICADORES DE LOS BOTONES
// -----------------------------------------------------

private object Choice {

    const val COLLABORATE = "collaborate"
    const val RECEIVE_HELP = "receive_help"

    const val HEALTH = "health"
    const val FOOD = "food"
    const val COMMUNITY = "community"

    const val EMOTIONAL = "emotional"
    const val PHYSICAL = "physical"
    const val SPIRITUAL = "spiritual"
    const val MEDICAL_CONSULTATIONS = "medical_consultations"
    const val MEDICATION_BANK = "medication_bank"

    const val PANTRY = "pantry"
    const val DINING = "dining"
    const val HOT_MEALS = "hot_meals"

    const val BAZAR = "bazar"
    const val STAYS = "stays"

    const val DONATIONS = "donations"
    const val VOLUNTEERING = "volunteering"
}

// -----------------------------------------------------
// 3. IDENTIFICADORES DE SERVICIOS
// -----------------------------------------------------

private object ServiceId {

    const val PANTRY = "pantry"
    const val DINING = "dining"
    const val HOT_MEALS = "hot_meals"

    const val COMMUNITY = "community"
    const val EMOTIONAL = "emotional"
    const val SPIRITUAL = "spiritual"

    const val CONSULTATIONS = "consultations"
    const val SPECIALISTS = "specialists"
    const val REHABILITATION = "rehabilitation"
    const val STUDIES = "studies"
    const val MEDICATION_BANK = "medication_bank"

    const val BAZAR = "bazar"
    const val STAYS = "stays"
}

// -----------------------------------------------------
// 4. CONFIGURACIÓN DE SERVICIOS
// -----------------------------------------------------

private data class ServiceConfig(
    val title: String,
    val color: Color,
    val requestButton: String? = null
)

private fun configFor(serviceId: String): ServiceConfig {

    return when (serviceId) {

        ServiceId.PANTRY -> ServiceConfig(
            "Despensas",
            Color(0xFFFFCC00),
            "Solicitar"
        )

        ServiceId.DINING -> ServiceConfig(
            "Comedor Palafox",
            Color(0xFF2FC653)
        )

        ServiceId.HOT_MEALS -> ServiceConfig(
            "Comidas calientes",
            Color(0xFFFF315B)
        )

        ServiceId.COMMUNITY -> ServiceConfig(
            "Comunidad y apoyo",
            Color(0xFF00C1CC)
        )

        ServiceId.BAZAR -> ServiceConfig(
            "Bazar",
            Color(0xFF2FC653)
        )

        ServiceId.STAYS -> ServiceConfig(
            "Estancias",
            Color(0xFFFF315B)
        )

        ServiceId.EMOTIONAL -> ServiceConfig(
            "Emocional",
            Color(0xFF00C1CC),
            "Contactar"
        )

        ServiceId.SPIRITUAL -> ServiceConfig(
            "Espiritual",
            Color(0xFFD22BDC),
            "Solicitar"
        )

        ServiceId.CONSULTATIONS -> ServiceConfig(
            "Consultas",
            Color(0xFFFFCC00),
            "Agendar"
        )

        ServiceId.SPECIALISTS -> ServiceConfig(
            "Especialistas",
            Color(0xFF2FC653),
            "Agendar"
        )

        ServiceId.REHABILITATION -> ServiceConfig(
            "Rehabilitación",
            Color(0xFF00C1CC),
            "Agendar"
        )

        ServiceId.STUDIES -> ServiceConfig(
            "Estudios",
            Color(0xFF6154F5),
            "Agendar"
        )

        ServiceId.MEDICATION_BANK -> ServiceConfig(
            "Banco de medicamentos",
            Color(0xFF6154F5)
        )

        else -> ServiceConfig(
            "Servicio",
            Color(0xFF384EA2)
        )
    }
}

// Convierte el enum del menú médico
// en un ID que podemos utilizar en la navegación.

private fun medicalServiceId(
    service: MedicalService
): String {

    return when (service) {

        MedicalService.CONSULTAS ->
            ServiceId.CONSULTATIONS

        MedicalService.ESPECIALISTAS ->
            ServiceId.SPECIALISTS

        MedicalService.REHABILITACION ->
            ServiceId.REHABILITATION

        MedicalService.ESTUDIOS ->
            ServiceId.STUDIES
    }
}

// -----------------------------------------------------
// 5. FUNCIONES AUXILIARES
// -----------------------------------------------------

private fun openDialer(context: Context, numero: String?) {

    if (numero.isNullOrBlank()) {
        Toast.makeText(
            context,
            "El teléfono de contacto aún no está disponible.",
            Toast.LENGTH_SHORT
        ).show()
        return
    }

    try {
        context.startActivity(
            Intent(Intent.ACTION_DIAL, Uri.parse("tel:$numero"))
        )
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "No se encontró una aplicación de teléfono",
            Toast.LENGTH_SHORT
        ).show()
    }
}

// Parroquias de la pantalla de ubicaciones anterior (respeta el filtro de decanato)
@Composable
private fun parroquiasDeUbicacion(
    navController: NavHostController,
    entry: androidx.navigation.NavBackStackEntry
): List<Ubicacion> {
    val ubicacionEntry = remember(entry) {
        runCatching { navController.getBackStackEntry(Routes.LOCATION) }.getOrNull()
    } ?: return emptyList()

    val vm: ParroquiasViewModel = viewModel(ubicacionEntry)
    return vm.ubicaciones
}

private fun enviarSolicitud(
    context: Context,
    parroquia: Ubicacion?,
    whatsappGeneral: String?,
    titulo: String,
    datos: String
) {
    val numero = parroquia?.whatsapp?.takeIf { it.isNotBlank() } ?: whatsappGeneral

    if (numero.isNullOrBlank()) {
        Toast.makeText(
            context,
            "El WhatsApp de contacto aún no está disponible.",
            Toast.LENGTH_SHORT
        ).show()
        return
    }

    val lineaParroquia = parroquia?.let { "\nParroquia: ${it.nombre}" } ?: ""
    abrirWhatsApp(context, numero, "$titulo$lineaParroquia\n$datos")
}

// -----------------------------------------------------
// 6. NAVEGACIÓN PRINCIPAL
// -----------------------------------------------------

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val context = LocalContext.current

    // Estado compartido del sonido orientativo
    var soundEnabled by rememberSaveable {
        mutableStateOf(true)
    }

    val onSoundChange: (Boolean) -> Unit = {
        soundEnabled = it
    }

    // Contactos generales de Cáritas: caché en memoria y recuperación al necesitarlos.
    var telefonoGeneral by remember { mutableStateOf<String?>(null) }
    var whatsappGeneral by remember { mutableStateOf<String?>(null) }
    val repoContacto = remember { ContactoRepository() }
    val scopeContacto = rememberCoroutineScope()
    val mutexTelefono = remember { Mutex() }
    val mutexWhatsApp = remember { Mutex() }
    var consultandoContacto by remember { mutableStateOf(false) }

    fun contactoEnMemoria(clave: String): String? =
        if (clave == "telefono_general") telefonoGeneral else whatsappGeneral

    suspend fun obtenerContactoGeneral(clave: String): String? {
        val mutex = if (clave == "telefono_general") mutexTelefono else mutexWhatsApp
        return withTimeoutOrNull(8_000L) {
            mutex.withLock {
                contactoEnMemoria(clave)?.takeIf { it.isNotBlank() }?.let {
                    return@withLock it
                }

                val numero = try {
                    repoContacto.obtener(clave)?.trim()?.takeIf { it.isNotBlank() }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null
                }

                if (clave == "telefono_general") {
                    telefonoGeneral = numero
                } else {
                    whatsappGeneral = numero
                }
                numero
            }
        }
    }

    LaunchedEffect(Unit) {
        // Ambas consultas son independientes.
        launch { obtenerContactoGeneral("telefono_general") }
        launch { obtenerContactoGeneral("whatsapp_general") }
    }

    fun conContactoGeneral(clave: String, accion: (String) -> Unit) {
        if (consultandoContacto) {
            Toast.makeText(context, "Espera un momento, estamos buscando el contacto.", Toast.LENGTH_SHORT).show()
            return
        }

        contactoEnMemoria(clave)?.takeIf { it.isNotBlank() }?.let {
            accion(it)
            return
        }

        val origen = navController.currentBackStackEntry
        consultandoContacto = true
        Toast.makeText(context, "Buscando el contacto de Cáritas…", Toast.LENGTH_SHORT).show()

        scopeContacto.launch {
            try {
                val numero = obtenerContactoGeneral(clave)
                // No abrir otra aplicación si el usuario abandonó la pantalla o la app.
                if (origen == null || navController.currentBackStackEntry !== origen ||
                    origen.lifecycle.currentState != Lifecycle.State.RESUMED
                ) return@launch

                if (numero.isNullOrBlank()) {
                    Toast.makeText(
                        context,
                        "No se pudo obtener el contacto de Cáritas. Revisa tu Internet y vuelve a intentarlo.",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    accion(numero)
                }
            } finally {
                consultandoContacto = false
            }
        }
    }

    fun enviarSolicitudConContacto(parroquia: Ubicacion?, titulo: String, datos: String) {
        // Si la parroquia ya tiene un WhatsApp, no hace falta consultar Supabase.
        if (!parroquia?.whatsapp.isNullOrBlank()) {
            enviarSolicitud(context, parroquia, null, titulo, datos)
        } else {
            conContactoGeneral("whatsapp_general") { numero ->
                enviarSolicitud(context, parroquia, numero, titulo, datos)
            }
        }
    }

    val onCall: () -> Unit = {
        conContactoGeneral("telefono_general") { numero -> openDialer(context, numero) }
    }

    val onBack: () -> Unit = {
        navController.popBackStack()
    }

    val narrador = rememberNarrador()
    var ultimoToque by remember { mutableLongStateOf(0L) }

    CompositionLocalProvider(
        LocalNarracion provides EstadoNarracion(narrador, soundEnabled, ultimoToque)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    // Detecta cualquier toque en la app sin bloquear los botones
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(PointerEventPass.Initial)
                            ultimoToque = System.currentTimeMillis()
                        }
                    }
                }
        ) {

            var mostrarAvisoPrivacidad by rememberSaveable { mutableStateOf(true) }
            NavHost(
                navController = navController,
                startDestination = Routes.WELCOME
            ) {

                // ---------------------------------------------
                // PANTALLA DE BIENVENIDA
                // ---------------------------------------------

                composable(Routes.WELCOME) {

                    NarracionPantalla(Guion.INICIO)

                    WelcomeScreen(
                        soundEnabled = soundEnabled,
                        onSoundChange = onSoundChange,
                        onPrivacyClick = { mostrarAvisoPrivacidad = true },
                        onStart = {
                            navController.navigate(
                                Routes.INITIAL_SELECTION
                            )
                        }
                    )
                }

                // ---------------------------------------------
                // SELECCIÓN INICIAL
                // ---------------------------------------------

                composable(Routes.INITIAL_SELECTION) {

                    NarracionPantalla(Guion.SELECCION_INICIAL)

                    SelectionScreen(
                        options = listOf(

                            SelectionOption(
                                text = "Quiero colaborar",
                                icon = R.drawable.moneyicon,
                                color = Color(0xFF1593F5),
                                id = Choice.COLLABORATE
                            ),

                            SelectionOption(
                                text = "Recibir ayuda",
                                icon = R.drawable.receive_help,
                                color = Color(0xFFFF315B),
                                id = Choice.RECEIVE_HELP
                            )
                        ),

                        soundEnabled = soundEnabled,
                        onSoundChange = onSoundChange,

                        onOptionClick = { option ->

                            when (option.id) {

                                Choice.COLLABORATE -> {
                                    navController.navigate(
                                        Routes.COLLABORATION_CATEGORIES
                                    )
                                }

                                Choice.RECEIVE_HELP -> {
                                    navController.navigate(
                                        Routes.HELP_CATEGORIES
                                    )
                                }
                            }
                        },

                        onBack = onBack,
                        onCall = onCall
                    )
                }

                // ---------------------------------------------
                // CATEGORÍAS GENERALES DE AYUDA
                // ---------------------------------------------

                composable(Routes.HELP_CATEGORIES) {

                    NarracionPantalla(Guion.CATEGORIAS_AYUDA)

                    SelectionScreen(
                        options = listOf(

                            SelectionOption(
                                text = "Salud",
                                icon = R.drawable.health,
                                color = Color(0xFFFF315B),
                                id = Choice.HEALTH
                            ),

                            SelectionOption(
                                text = "Alimento",
                                icon = R.drawable.food,
                                color = Color(0xFFFF891F),
                                id = Choice.FOOD
                            ),

                            SelectionOption(
                                text = "Comunidad y apoyo",
                                icon = R.drawable.communityandsupport,
                                color = Color(0xFF00C1CC),
                                id = Choice.COMMUNITY
                            )
                        ),

                        soundEnabled = soundEnabled,
                        onSoundChange = onSoundChange,

                        onOptionClick = { option ->

                            when (option.id) {

                                Choice.HEALTH -> {
                                    navController.navigate(
                                        Routes.HEALTH_CATEGORIES
                                    )
                                }

                                Choice.FOOD -> {
                                    navController.navigate(
                                        Routes.FOOD_CATEGORIES
                                    )
                                }

                                Choice.COMMUNITY -> {
                                    navController.navigate(
                                        Routes.COMMUNITY_CATEGORIES
                                    )
                                }

                                Choice.BAZAR -> {
                                    navController.navigate(
                                        Routes.location(ServiceId.BAZAR)
                                    )
                                }
                            }
                        },

                        onBack = onBack,
                        onCall = onCall
                    )
                }


                // ---------------------------------------------
                // CATEGORÍAS DE COMUNIDAD Y APOYO
                // ---------------------------------------------

                composable(Routes.COMMUNITY_CATEGORIES) {

                    NarracionPantalla(Guion.CATEGORIAS_COMUNIDAD)

                    SelectionScreen(
                        options = listOf(

                            SelectionOption(
                                text = "Estancias",
                                icon = R.drawable.estancias,
                                color = Color(0xFFFF315B),
                                id = Choice.STAYS
                            ),

                            SelectionOption(
                                text = "Bazar",
                                icon = R.drawable.bazar,
                                color = Color(0xFF2FC653),
                                id = Choice.BAZAR
                            )
                        ),

                        soundEnabled = soundEnabled,
                        onSoundChange = onSoundChange,

                        onOptionClick = { option ->

                            when (option.id) {

                                Choice.STAYS -> {
                                    navController.navigate(
                                        Routes.STAYS_SCREEN
                                    )
                                }

                                Choice.BAZAR -> {
                                    navController.navigate(
                                        Routes.location(ServiceId.BAZAR)
                                    )
                                }
                            }
                        },

                        onBack = onBack,
                        onCall = onCall
                    )
                }


                // ---------------------------------------------
                // PANTALLA DE ESTANCIAS
                // ---------------------------------------------

                composable(Routes.STAYS_SCREEN) {

                    NarracionPantalla(
                        Guion.ESTANCIAS
                    )

                    val parroquiasVm: ParroquiasViewModel =
                        viewModel()

                    LaunchedEffect(Unit) {

                        parroquiasVm.cargar(
                            ServiceId.STAYS
                        )
                    }

                    StaysScreen(
                        estancias = parroquiasVm.ubicaciones,
                        cargando = parroquiasVm.cargando,
                        error = parroquiasVm.error,
                        onReintentar = { parroquiasVm.cargar(ServiceId.STAYS) },
                        onBack = onBack,
                        onCall = onCall
                    )
                }



                // ---------------------------------------------
                // CATEGORÍAS DE SALUD
                // ---------------------------------------------

                composable(Routes.HEALTH_CATEGORIES) {

                    NarracionPantalla(Guion.CATEGORIAS_SALUD)

                    SelectionScreen(
                        options = listOf(

                            SelectionOption(
                                text = "Emocional",
                                icon = R.drawable.emotional,
                                color = Color(0xFF00C1CC),
                                id = Choice.EMOTIONAL
                            ),

                            SelectionOption(
                                text = "Física",
                                icon = R.drawable.fisica,
                                color = Color(0xFF6154F5),
                                id = Choice.PHYSICAL
                            ),

                            SelectionOption(
                                text = "Espiritual",
                                icon = R.drawable.espiritual,
                                color = Color(0xFFD22BDC),
                                id = Choice.SPIRITUAL
                            )
                        ),

                        soundEnabled = soundEnabled,
                        onSoundChange = onSoundChange,

                        onOptionClick = { option ->

                            when (option.id) {

                                Choice.EMOTIONAL -> {
                                    navController.navigate(
                                        Routes.location(
                                            ServiceId.EMOTIONAL
                                        )
                                    )
                                }

                                Choice.PHYSICAL -> {
                                    navController.navigate(
                                        Routes.PHYSICAL_CATEGORIES
                                    )
                                }

                                Choice.SPIRITUAL -> {
                                    navController.navigate(
                                        Routes.location(
                                            ServiceId.SPIRITUAL
                                        )
                                    )
                                }
                            }
                        },

                        onBack = onBack,
                        onCall = onCall
                    )
                }

                // ---------------------------------------------
                // CATEGORÍAS DE ALIMENTO
                // ---------------------------------------------

                composable(Routes.FOOD_CATEGORIES) {

                    NarracionPantalla(Guion.CATEGORIAS_ALIMENTO)

                    SelectionScreen(
                        options = listOf(

                            SelectionOption(
                                text = "Despensas",
                                icon = R.drawable.despensas,
                                color = Color(0xFFFFCC00),
                                id = Choice.PANTRY
                            ),

                            SelectionOption(
                                text = "Comedor Palafox",
                                icon = R.drawable.comedorpalafox,
                                color = Color(0xFF2FC653),
                                id = Choice.DINING
                            ),

                            SelectionOption(
                                text = "Comidas calientes",
                                icon = R.drawable.comidascalientes,
                                color = Color(0xFFFF315B),
                                id = Choice.HOT_MEALS
                            )
                        ),

                        soundEnabled = soundEnabled,
                        onSoundChange = onSoundChange,

                        onOptionClick = { option ->

                            when (option.id) {

                                Choice.PANTRY -> {
                                    navController.navigate(
                                        Routes.location(
                                            ServiceId.PANTRY
                                        )
                                    )
                                }

                                Choice.DINING -> {
                                    navController.navigate(
                                        Routes.location(
                                            ServiceId.DINING
                                        )
                                    )
                                }

                                Choice.HOT_MEALS -> {
                                    navController.navigate(
                                        Routes.location(
                                            ServiceId.HOT_MEALS
                                        )
                                    )
                                }
                            }
                        },

                        onBack = onBack,
                        onCall = onCall
                    )
                }


            // ---------------------------------------------
            // CATEGORÍAS DE SALUD FÍSICA
            // ---------------------------------------------

                composable(Routes.PHYSICAL_CATEGORIES) {

                    NarracionPantalla(Guion.CATEGORIAS_FISICAS)

                    SelectionScreen(
                        options = listOf(

                            SelectionOption(
                                text = "Consultas",
                                icon = R.drawable.consultas,
                                color = Color(0xFF00C1CC),
                                id = Choice.MEDICAL_CONSULTATIONS
                            ),

                            SelectionOption(
                                text = "Banco de medicamentos",
                                icon = R.drawable.bancomedicamentos,
                                color = Color(0xFF6154F5),
                                id = Choice.MEDICATION_BANK
                            )
                        ),

                        soundEnabled = soundEnabled,
                        onSoundChange = onSoundChange,

                        onOptionClick = { option ->

                            when (option.id) {

                                Choice.MEDICAL_CONSULTATIONS -> {
                                    navController.navigate(
                                        Routes.MEDICAL_SERVICES
                                    )
                                }

                                Choice.MEDICATION_BANK -> {
                                    navController.navigate(
                                        Routes.location(
                                            ServiceId.MEDICATION_BANK
                                        )
                                    )
                                }
                            }
                        },

                        onBack = onBack,
                        onCall = onCall
                    )
                }


                // ---------------------------------------------
                // MENÚ DE LOS CUATRO SERVICIOS MÉDICOS
                // ---------------------------------------------

                composable(Routes.MEDICAL_SERVICES) {

                    NarracionPantalla(Guion.SERVICIOS_MEDICOS)

                    MedicalServicesScreen(
                        soundEnabled = soundEnabled,
                        onSoundChange = onSoundChange,

                        onServiceClick = { service ->

                            val serviceId = medicalServiceId(service)

                            navController.navigate(
                                Routes.location(serviceId)
                            )
                        },

                        onBack = onBack,
                        onCall = onCall
                    )
                }

                // ---------------------------------------------
                // UBICACIONES DE CADA SERVICIO
                // ---------------------------------------------

                composable(
                    route = Routes.LOCATION,
                    arguments = listOf(
                        navArgument("serviceId") {
                            type = NavType.StringType
                        }
                    )
                ) { entry ->

                    val serviceId = entry.arguments
                        ?.getString("serviceId")
                        .orEmpty()

                    val service = configFor(serviceId)
                    val parroquiasVm: ParroquiasViewModel = viewModel()

                    LaunchedEffect(serviceId) {
                        parroquiasVm.cargar(serviceId)
                    }

                    val textoNarracion = when {
                        parroquiasVm.cargando -> null
                        parroquiasVm.error != null -> Guion.ERROR_LUGARES
                        parroquiasVm.ubicaciones.isEmpty() -> Guion.SIN_LUGARES
                        else -> parroquiasVm.ubicaciones.first().let {
                            Guion.ubicaciones(service.title, it.nombre, it.direccion)
                        }
                    }
                    val textoAlFiltrar = parroquiasVm.ubicaciones.firstOrNull()?.let {
                        Guion.primerLugar(it.nombre, it.direccion)
                    }

                    NarracionPantalla(
                        texto = textoNarracion?.let {
                            if (serviceId == ServiceId.SPIRITUAL) {
                                "$it Toca Solicitar para pedir apoyo espiritual."
                            } else {
                                it
                            }
                        },
                        repetir = false,
                        textoSiCambia = textoAlFiltrar
                    )

                    val pedirUbicacion = rememberPedirUbicacion(
                        onUbicacion = { lat, lng ->
                            parroquiasVm.ordenarPorCercania(lat, lng)
                        },
                        onError = { mensaje ->
                            Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
                        }
                    )
                    var mostrarDecanatos by remember { mutableStateOf(false) }
                    var mostrarContactoEmocional by remember { mutableStateOf(false) }

                    // El botón inferior depende del servicio.
                    val onRequest: (() -> Unit)? = when (serviceId) {


                        ServiceId.EMOTIONAL -> ({

                            when {

                                parroquiasVm.cargando -> {
                                    Toast.makeText(
                                        context,
                                        "Espera a que carguen los centros.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                parroquiasVm.error != null -> {
                                    Toast.makeText(
                                        context,
                                        "No se pudieron cargar los centros.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                parroquiasVm.ubicaciones.isEmpty() -> {
                                    enviarSolicitudConContacto(
                                        parroquia = null,
                                        titulo = "Solicitud de información",
                                        datos = "Hola, me gustaría recibir información sobre el servicio de apoyo psicológico."
                                    )
                                }

                                else -> {
                                    mostrarContactoEmocional = true
                                }
                            }
                        })


                        ServiceId.SPIRITUAL -> ({
                            navController.navigate(
                                Routes.SPIRITUAL_FORM
                            )
                        })

                        ServiceId.PANTRY -> ({
                            navController.navigate(
                                Routes.PANTRY_FORM
                            )
                        })

                        ServiceId.CONSULTATIONS,
                        ServiceId.SPECIALISTS,
                        ServiceId.REHABILITATION,
                        ServiceId.STUDIES -> ({

                            navController.navigate(
                                Routes.appointment(serviceId)
                            )
                        })

                        else -> null
                    }

                    LocationScreen(
                        options = LocationOption(
                            text = service.title,
                            color = service.color
                        ),

                        ubicaciones = parroquiasVm.ubicaciones,
                        cargando = parroquiasVm.cargando,
                        error = parroquiasVm.error,
                        onReintentar = { parroquiasVm.cargar(serviceId) },

                        requestActionLabel = service.requestButton,
                        onRequest = onRequest,

                        onNearMe = pedirUbicacion,

                        onOtherLocation = { mostrarDecanatos = true },
                        filtroDecanato = parroquiasVm.decanatoSeleccionado,
                        onQuitarFiltro = { parroquiasVm.filtrarPorDecanato(null) },

                        onBack = onBack,
                        onCall = onCall
                    )
                    if (mostrarDecanatos) {
                        SelectorDecanato(
                            decanatos = parroquiasVm.decanatos,
                            seleccionado = parroquiasVm.decanatoSeleccionado,
                            onSeleccionar = { decanato ->
                                parroquiasVm.filtrarPorDecanato(decanato)
                                mostrarDecanatos = false
                            },
                            onCerrar = { mostrarDecanatos = false }
                        )
                    }


                    if (mostrarContactoEmocional) {

                        SelectorParroquiaEnvio(
                            parroquias = parroquiasVm.ubicaciones,

                            onSeleccionar = { parroquia ->

                                mostrarContactoEmocional = false

                                enviarSolicitudConContacto(
                                    parroquia = parroquia,
                                    titulo = "Solicitud de información",
                                    datos = "Hola, me gustaría recibir información sobre el servicio de apoyo psicológico."
                                )
                            },

                            onCerrar = {
                                mostrarContactoEmocional = false
                            }
                        )
                    }

                }


                // ---------------------------------------------
                // CATEGORÍAS DE COLABORACIÓN
                // ---------------------------------------------

                composable(Routes.COLLABORATION_CATEGORIES) {

                    NarracionPantalla(
                        Guion.CATEGORIAS_COLABORACION
                    )

                    SelectionScreen(
                        options = listOf(

                            SelectionOption(
                                text = "Donaciones",
                                icon = R.drawable.moneyicon,
                                color = Color(0xFF1593F5),
                                id = Choice.DONATIONS
                            ),

                            SelectionOption(
                                text = "Voluntariado",
                                icon = R.drawable.communityandsupport,
                                color = Color(0xFF2FC653),
                                id = Choice.VOLUNTEERING
                            )
                        ),

                        soundEnabled = soundEnabled,
                        onSoundChange = onSoundChange,

                        onOptionClick = { option ->

                            when (option.id) {

                                Choice.DONATIONS -> {

                                    navController.navigate(
                                        Routes.COLLABORATION
                                    )
                                }

                                Choice.VOLUNTEERING -> {

                                    enviarSolicitudConContacto(
                                        parroquia = null,
                                        titulo = "Solicitud de voluntariado",
                                        datos = "Hola, me gustaría recibir información sobre cómo participar como voluntario en Cáritas Puebla."
                                    )
                                }
                            }
                        },

                        onBack = onBack,
                        onCall = onCall
                    )
                }


                // ---------------------------------------------
                // FORMULARIO DE COLABORACIONES
                // ---------------------------------------------

                composable(Routes.COLLABORATION) {

                    NarracionPantalla(Guion.COLABORACION, repetir = false)

                    CollaborationScreen(
                        onBack = onBack,
                        onCall = onCall,

                        onSubmit = { request ->
                            val datos = listOf(
                                "Concepto: ${request.concept}",
                                "Cantidad: ${request.quantity}"
                            ).joinToString("\n")

                            enviarSolicitudConContacto(
                                parroquia = null,
                                titulo = "Quiero colaborar",
                                datos = datos
                            )
                        }
                    )
                }


            // ---------------------------------------------
            // FORMULARIO DE APOYO ESPIRITUAL
            // ---------------------------------------------

                composable(Routes.SPIRITUAL_FORM) { entry ->

                    NarracionPantalla(
                        Guion.SOLICITAR_ESPIRITUAL,
                        repetir = false
                    )

                    val parroquias = parroquiasDeUbicacion(
                        navController,
                        entry
                    )

                    var datosPendientes by remember {
                        mutableStateOf<String?>(null)
                    }

                    val titulo = "Solicitud de apoyo espiritual"

                    SpiritualFormScreen(
                        onBack = onBack,
                        onCall = onCall,

                        onSubmit = { request ->

                            val datos = listOf(
                                "Nombre: ${request.fullName}",
                                "Teléfono: ${request.phone}",
                                "Tipo de apoyo: ${request.supportType}"
                            ).joinToString("\n")

                            if (parroquias.isEmpty()) {

                                enviarSolicitudConContacto(
                                    parroquia = null,
                                    titulo = titulo,
                                    datos = datos
                                )

                            } else {
                                datosPendientes = datos
                            }
                        }
                    )

                    datosPendientes?.let { datos ->

                        SelectorParroquiaEnvio(
                            parroquias = parroquias,

                            onSeleccionar = { parroquia ->

                                datosPendientes = null

                                enviarSolicitudConContacto(
                                    parroquia = parroquia,
                                    titulo = titulo,
                                    datos = datos
                                )
                            },

                            onCerrar = {
                                datosPendientes = null
                            }
                        )
                    }
                }




                // ---------------------------------------------
                // FORMULARIO DE DESPENSAS
                // ---------------------------------------------

                composable(Routes.PANTRY_FORM) { entry ->

                    NarracionPantalla(Guion.FORMULARIO_DESPENSA, repetir = false)

                    val parroquias = parroquiasDeUbicacion(navController, entry)
                    var datosPendientes by remember { mutableStateOf<String?>(null) }

                    PantryFormScreen(
                        onBack = onBack,
                        onCall = onCall,

                        onSubmit = { request ->
                            val datos = listOf(
                                "Nombre: ${request.fullName}",
                                "Teléfono: ${request.phone}",
                                "Integrantes de la familia: ${request.familyMembers}",
                                "Tallas y pesos: ${request.heightsAndWeights}"
                            ).joinToString("\n")

                            if (parroquias.isEmpty()) {
                                enviarSolicitudConContacto(null, "Solicitud de despensa", datos)
                            } else {
                                datosPendientes = datos
                            }
                        }
                    )

                    datosPendientes?.let { datos ->
                        SelectorParroquiaEnvio(
                            parroquias = parroquias,
                            onSeleccionar = { parroquia ->
                                datosPendientes = null
                                enviarSolicitudConContacto(parroquia, "Solicitud de despensa", datos)
                            },
                            onCerrar = { datosPendientes = null }
                        )
                    }
                }

                // ---------------------------------------------
                // FORMULARIO DE CITAS
                // ---------------------------------------------

                composable(
                    route = Routes.APPOINTMENT,
                    arguments = listOf(
                        navArgument("serviceId") {
                            type = NavType.StringType
                        }
                    )
                ) { entry ->

                    val serviceId = entry.arguments
                        ?.getString("serviceId")
                        .orEmpty()

                    val serviceName = configFor(serviceId).title

                    NarracionPantalla(Guion.AGENDAR, repetir = false)


                    val parroquias = parroquiasDeUbicacion(navController, entry)
                    var datosPendientes by remember { mutableStateOf<String?>(null) }
                    val titulo = "Solicitud de cita: $serviceName"

                    AppointmentScreen(
                        service = serviceName,

                        onBack = onBack,
                        onCall = onCall,

                        onSubmit = { request ->
                            val datos = listOf(
                                "Nombre: ${request.fullName}",
                                "CURP: ${request.curp}",
                                "Edad: ${request.age}",
                                "Teléfono: ${request.phone}"
                            ).joinToString("\n")

                            if (parroquias.isEmpty()) {
                                enviarSolicitudConContacto(null, titulo, datos)
                            } else {
                                datosPendientes = datos
                            }
                        }
                    )

                    datosPendientes?.let { datos ->
                        SelectorParroquiaEnvio(
                            parroquias = parroquias,
                            onSeleccionar = { parroquia ->
                                datosPendientes = null
                                enviarSolicitudConContacto(parroquia, titulo, datos)
                            },
                            onCerrar = { datosPendientes = null }
                        )
                    }
                }
            }
            if (mostrarAvisoPrivacidad) {

                PrivacyNoticeDialog(
                    onClose = {
                        mostrarAvisoPrivacidad = false
                    }
                )
            }
        }
    }
}
