package org.caritaspuebla.app.data

object ClavesServicio {

    private val claves = mapOf(
        "pantry"         to listOf("S15","S14"),
        "dining"         to listOf("S8"),  // Comedor Palafox
        "hot_meals"      to listOf("S9"),  // Comidas calientes
        "bazar" to listOf("S6"),
        "stays" to listOf("S16"),  // bazar y estancias infantiles
        "emotional"      to listOf("S2"),  // Emocional
        "spiritual"      to listOf("S18"),  // Espiritual
        "consultations"  to listOf("S10","S11", "S19"),  // Consultas
        "specialists"    to listOf("S7"),  // Especialistas
        "rehabilitation" to listOf("S1","S17"),  // Rehabilitación
        "studies"        to listOf("S19"),  // Estudios
        "medication_bank" to listOf("S5")
    )

    fun para(serviceId: String): List<String>? = claves[serviceId]}