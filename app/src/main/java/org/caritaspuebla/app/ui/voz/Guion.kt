package org.caritaspuebla.app.ui.voz


    /** Textos del sonido orientativo. Si cambia el guion, se edita aquí. */
object Guion {

        const val INICIO =
            "Bienvenido a CáritApp Para empezar, toca el botón ¡Hola! Comencemos " +
                    "Si quieres apagar esta voz, usa el interruptor de Sonido orientativo, arriba a la derecha."

        const val SELECCION_INICIAL =
            "¿Si quieres apoyar a Cáritas, toca el botón azul, Quiero colaborar. " +
                    "Si estas en busca de un servicio, toca el botón rojo, Recibir ayuda"

        const val COLABORACION =
            "Gracias por querer colaborar. En Concepto, escribe qué quieres donar, y en Cantidad, cuánto. " +
                    "Al terminar, toca Enviar y se abrirá WhatsApp con tu mensaje listo."

        const val CATEGORIAS_AYUDA =
            "¿Qué tipo de ayuda necesitas? Puedes elegir Salud, el botón rojo; Alimento, el botón naranja; " +
                    "o Comunidad y apoyo, el botón azul de abajo."

        const val CATEGORIAS_COMUNIDAD =
            "Toca el botón rojo de Estancias para conocer los lugares de alojamiento, " + "o el botón verde de Bazar para consultar los bazares de Cáritas."

        const val CATEGORIAS_SALUD =
            "¿Qué parte de tu salud quieres atender? Elige el boton azul para Emocional; " +
                    "el boton morado para Física o el boton rosa para Espiritual."

        const val CATEGORIAS_FISICAS =
            "Toca el botón azul de Consultas para conocer los servicios médicos disponibles, " + "o el botón morado de Banco de medicamentos para encontrar los centros que ofrecen este servicio."

        const val SERVICIOS_MEDICOS =
            "Toca el boton segun el tipo de atención que necesitas: amarillo para Consultas, verde para Especialistas" +
                    " o azul para Rehabilitación morado para Estudios."

        const val AGENDAR =
            "Para agendar, escribe tu nombre completo, tu CURP, tu edad y tu teléfono. Al terminar, toca Enviar."

        const val SOLICITAR_ESPIRITUAL =
            "Para pedir apoyo espiritual, escribe tu nombre completo " +
                    "y tu teléfono. Puedes elegir el tipo de apoyo que necesitas. " +
                    "Al terminar, toca Enviar."

        const val CATEGORIAS_ALIMENTO =
            "¿Qué apoyo con alimentos buscas? Puedes elegir Despensas, Comedor Palafox o Comidas calientes."

        const val FORMULARIO_DESPENSA =
            "Para solicitar una despensa, escribe tu nombre completo, tu teléfono, cuántas personas viven contigo " +
                    "y la talla y el peso de cada una. Al terminar, toca Enviar."

        const val SIN_LUGARES =
            "Por ahora no hay lugares con este servicio. Toca Llamar para hablar con Cáritas."

        const val ERROR_LUGARES =
            "No pudimos cargar los lugares. Revisa tu conexión a internet."

        const val RECORDATORIO =
            "¿Necesitas ayuda? Toca el botón Llamar para hablar con Cáritas."

        const val ESTANCIAS =
            "Aquí puedes consultar información sobre asilos " +
                    "y estancias infantiles de Cáritas. " +
                    "Toca el ícono del mapa para conocer la ubicación " +
                    "de cada centro disponible. " +
                    "Si necesitas más información, toca Llamar."

        const val CATEGORIAS_COLABORACION =
            "Gracias por querer colaborar con Cáritas. " +
                    "Toca el botón azul de Donaciones si deseas realizar una aportación, " +
                    "o el botón verde de Voluntariado si deseas participar como voluntario."



        fun ubicaciones(servicio: String, primero: String, direccion: String): String {
            val dondeEsta = if (direccion.isNotBlank()) ", en $direccion" else ""
            return "Estos son los lugares donde puedes recibir $servicio. " +
                    "El primero es $primero$dondeEsta. Toca el ícono del mapa para ver cómo llegar. " +
                    "Toca Cerca de mí para ver primero los lugares más cercanos, " +
                    "u Otra ubicación para buscar por decanato."
        }
        fun primerLugar(nombre: String, direccion: String): String {
            val dondeEsta = if (direccion.isNotBlank()) ", en $direccion" else ""
            return "Ahora el primero es $nombre$dondeEsta."
        }
}
