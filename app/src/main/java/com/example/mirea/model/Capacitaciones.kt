package com.example.mirea.model

data class Capacitacion(val titulo: String, val minutos: Int, val puntos: List<String>)

/**
 * Microcapacitaciones: lecturas cortas basadas en la guía de primeros auxilios psicológicos de la OMS,
 * la guía del Minedu sobre conductas autoagresivas y los protocolos de la R.M. 274-2020-MINEDU.
 */
object Capacitaciones {

    val lista = listOf(
        Capacitacion(
            "Qué son los primeros auxilios psicológicos", 2, listOf(
                "Son una ayuda humana y práctica para alguien que pasa por una situación difícil.",
                "No son terapia ni diagnóstico. Cualquier docente puede darlos.",
                "Se basan en tres acciones: observar, escuchar y conectar con ayuda.",
                "El objetivo es que el estudiante se sienta seguro y llegue al apoyo que necesita."
            )
        ),
        Capacitacion(
            "Cómo escuchar sin juzgar", 3, listOf(
                "Busca un lugar privado y tranquilo, sin otros estudiantes alrededor.",
                "Deja que hable a su ritmo. No lo presiones para que cuente detalles.",
                "Valida lo que siente: \"Tiene sentido que te sientas así\".",
                "Evita frases como \"no es para tanto\" o \"tienes que ser fuerte\".",
                "Si hay riesgo, no prometas guardar el secreto: explícale que buscarás ayuda para cuidarlo."
            )
        ),
        Capacitacion(
            "Señales de alerta de riesgo suicida", 3, listOf(
                "Habla de morir o de no querer vivir, aunque parezca en broma.",
                "Se despide, regala sus cosas o deja mensajes de despedida en redes.",
                "Tiene heridas que no explica o que oculta con la ropa.",
                "Preguntar directamente si piensa en suicidarse no le mete la idea: abre la conversación.",
                "Si hay riesgo, no lo dejes solo y sigue la ruta de nivel Rojo de la evaluación."
            )
        ),
        Capacitacion(
            "Qué hacer ante un caso de violencia", 3, listOf(
                "No interrogues al estudiante ni le pidas que repita su relato.",
                "No confrontes al estudiante agredido con quien lo agredió.",
                "Informa al director el mismo día.",
                "El colegio registra el caso en el Libro de Incidencias y en SíseVe.",
                "Los plazos y la denuncia dependen del tipo de violencia: la evaluación te muestra la ruta."
            )
        ),
        Capacitacion(
            "Cómo acompañar una crisis de angustia", 2, listOf(
                "Mantén la calma y háblale con voz serena.",
                "Llévalo a un lugar tranquilo, con pocas personas.",
                "Invítalo a respirar lento y profundo, al mismo ritmo que tú.",
                "Quédate con él hasta que se calme.",
                "Después conversa con él e informa al tutor."
            )
        ),
        Capacitacion(
            "Cuidar de ti también", 2, listOf(
                "Es normal sentirse afectado después de atender una situación difícil.",
                "Conversa con un colega de confianza, sin dar datos del estudiante.",
                "Tu rol es acompañar y derivar: no tienes que resolverlo solo.",
                "La Línea 113 también es para ti."
            )
        )
    )
}
