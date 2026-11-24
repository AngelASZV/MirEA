package com.example.mirea.model

/** Niveles de alerta, de mayor a menor urgencia. */
enum class Nivel { EMERGENCIA, ROJO, AMBAR, VERDE, SIN_SENALES }

/**
 * Lo que devuelve la evaluación.
 * No guarda las respuestas una por una: solo lo necesario para orientar.
 */
data class Resultado(
    val nivel: Nivel,
    /** Banderas rojas marcadas (A1..A6). Vacío si el nivel no es ROJO. */
    val banderas: List<String>,
    /** Cuántas señales del bloque B se marcaron. */
    val cantidadSenales: Int,
    /** A7: crisis de angustia o pánico. */
    val hayCrisis: Boolean,
    /** B6: acoso entre estudiantes. */
    val hayAcoso: Boolean,
    /** Marcó riesgo suicida o autolesión y ninguna bandera de violencia. */
    val recordarViolencia: Boolean
)

object Reglas {

    /** Decisión de diseño del equipo. Si el psicólogo que valide sugiere otro número, se cambia aquí. */
    const val UMBRAL_SENALES = 3

    private val BANDERAS_ROJAS = listOf("A1", "A2", "A3", "A4", "A5", "A6")
    private val BANDERAS_VIOLENCIA = listOf("A3", "A4", "A5", "A6")

    /**
     * @param si ids de las preguntas respondidas con Sí (por ejemplo: setOf("B1", "B4", "C1")).
     * Las reglas se evalúan en orden y se aplica la primera que se cumple.
     */
    fun evaluar(si: Set<String>): Resultado {
        val banderas = BANDERAS_ROJAS.filter { it in si }
        val cantidadSenales = Cuestionario.senales.count { it.id in si }
        val hayCrisis = "A7" in si
        val hayAcoso = "B6" in si
        val persisteOAfecta = "C1" in si || "C2" in si
        val recordarViolencia =
            ("A1" in si || "A2" in si) && BANDERAS_VIOLENCIA.none { it in si }

        val nivel = when {
            "E1" in si -> Nivel.EMERGENCIA                              // R0
            banderas.isNotEmpty() -> Nivel.ROJO                         // R1
            hayCrisis -> Nivel.AMBAR                                    // R2
            hayAcoso -> Nivel.AMBAR                                     // R3
            cantidadSenales >= UMBRAL_SENALES -> Nivel.AMBAR            // R4
            cantidadSenales >= 1 && persisteOAfecta -> Nivel.AMBAR      // R4
            cantidadSenales >= 1 -> Nivel.VERDE                         // R5
            else -> Nivel.SIN_SENALES                                   // R6
        }

        return Resultado(
            nivel = nivel,
            banderas = if (nivel == Nivel.ROJO) banderas else emptyList(),
            cantidadSenales = cantidadSenales,
            hayCrisis = hayCrisis,
            hayAcoso = hayAcoso,
            recordarViolencia = nivel == Nivel.ROJO && recordarViolencia
        )
    }
}
