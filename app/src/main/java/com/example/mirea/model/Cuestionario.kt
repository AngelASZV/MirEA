package com.example.mirea.model

/**
 * Bloques del cuestionario. Cada bloque tiene un título corto y la
 * instrucción que se le muestra al docente encima de la pregunta.
 */
enum class Bloque(val titulo: String, val instruccion: String) {
    EMERGENCIA(
        "Emergencia",
        "Antes de empezar:"
    ),
    BANDERA(
        "Situaciones graves",
        "Marca Sí si has visto, escuchado o te han contado alguna de estas situaciones."
    ),
    SENAL(
        "Señales de alerta",
        "Piensa en las últimas semanas. Marca los cambios que has notado respecto a cómo era antes."
    ),
    CONTEXTO(
        "Contexto",
        "Sobre los cambios que marcaste:"
    )
}

/** Una pregunta de Sí/No. El id (E1, A1, B1, C1...) es el que usan las reglas. */
data class Pregunta(
    val id: String,
    val bloque: Bloque,
    val texto: String
)

/**
 * Todas las preguntas de la evaluación rápida.
 * El respaldo institucional de cada una está en el documento
 * "MirEA — Cuestionario de cribado y reglas de decisión".
 */
object Cuestionario {

    val emergencia = listOf(
        Pregunta("E1", Bloque.EMERGENCIA,
            "¿El estudiante está en peligro inmediato ahora mismo? (está herido, intentó hacerse daño, está siendo agredido o hay un arma)")
    )

    val banderas = listOf(
        Pregunta("A1", Bloque.BANDERA,
            "¿Ha dicho, escrito o dibujado que quiere morir, desaparecer o que \"ya no estará\", o se sabe que ya intentó hacerse daño antes?"),
        Pregunta("A2", Bloque.BANDERA,
            "¿Tiene cortes, quemaduras u otras lesiones que parece haberse hecho a sí mismo?"),
        Pregunta("A3", Bloque.BANDERA,
            "¿Ha contado, directa o indirectamente, que alguien lo tocó o abusó sexualmente, o muestra señales físicas de ello?"),
        Pregunta("A4", Bloque.BANDERA,
            "¿Tiene golpes, heridas o moretones sin explicación coherente, o ha dicho que lo maltratan en casa?"),
        Pregunta("A5", Bloque.BANDERA,
            "¿Fue agredido por otro estudiante con lesiones o con un arma, o amenaza con dañar gravemente a alguien?"),
        Pregunta("A6", Bloque.BANDERA,
            "¿Ha sido humillado, golpeado o acosado sexualmente por un docente u otro trabajador del colegio?"),
        Pregunta("A7", Bloque.BANDERA,
            "¿Ha tenido una crisis intensa de angustia o pánico? (no puede respirar, tiembla, no logra calmarse)")
    )

    val senales = listOf(
        Pregunta("B1", Bloque.SENAL, "¿Se le ve triste, decaído o llora con frecuencia?"),
        Pregunta("B2", Bloque.SENAL,
            "¿Está más irritable, nervioso o preocupado que de costumbre? (por ejemplo, se come las uñas, tartamudea o tiene tics)"),
        Pregunta("B3", Bloque.SENAL, "¿Perdió interés en cosas que antes disfrutaba?"),
        Pregunta("B4", Bloque.SENAL, "¿Se aísla o evita a sus compañeros?"),
        Pregunta("B5", Bloque.SENAL, "¿Reacciona con agresividad de forma repetida o sin motivo claro?"),
        Pregunta("B6", Bloque.SENAL,
            "¿Sus compañeros lo insultan, excluyen, se burlan de él o lo empujan de forma repetida?"),
        Pregunta("B7", Bloque.SENAL, "¿Bajó su rendimiento de forma repentina o le cuesta concentrarse?"),
        Pregunta("B8", Bloque.SENAL,
            "¿Falta o llega tarde seguido sin justificación, o evita volver a casa?"),
        Pregunta("B9", Bloque.SENAL, "¿Se queda dormido o se le ve muy cansado en clase?"),
        Pregunta("B10", Bloque.SENAL, "¿Se queja seguido de dolor de cabeza o de estómago?"),
        Pregunta("B11", Bloque.SENAL,
            "¿Llega sin haber comido, descuidado en su aseo, o asume tareas de adulto? (cuidar hermanos, trabajar)"),
        Pregunta("B12", Bloque.SENAL,
            "¿Hay indicios de consumo de alcohol o drogas, u otras conductas de riesgo?")
    )

    val contexto = listOf(
        Pregunta("C1", Bloque.CONTEXTO, "¿Estos cambios llevan más de dos semanas o están empeorando?"),
        Pregunta("C2", Bloque.CONTEXTO, "¿Le impiden participar, aprender o relacionarse como antes?")
    )

    /** Las preguntas en el orden en que se muestran. */
    val todas: List<Pregunta> = emergencia + banderas + senales + contexto
}
