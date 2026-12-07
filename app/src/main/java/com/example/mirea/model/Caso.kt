package com.example.mirea.model

import java.util.concurrent.TimeUnit

/** Una evaluación anterior del caso: cuándo fue y qué nivel salió. */
data class Registro(val fecha: Long, val nivel: Nivel)

/**
 * Un caso guardado por el docente.
 * Por privacidad solo guarda un código interno, el aula y el resultado de la evaluación;
 * nunca el nombre, el DNI ni las respuestas una por una.
 */
data class Caso(
    val id: Long,
    val codigo: String,
    val aula: String,
    /** Fecha de la última evaluación. */
    val fecha: Long,
    /** Resultado de la última evaluación. */
    val resultado: Resultado,
    /** Pasos cumplidos: posición del paso en la lista de Orientacion.pasos -> hora en que se marcó. */
    val pasosHechos: Map<Int, Long> = emptyMap(),
    /** Evaluaciones anteriores, de la más antigua a la más reciente. */
    val historial: List<Registro> = emptyList()
) {
    /** Lo que se muestra como nombre del caso: "EST-0147 · 3B" o solo "EST-0147". */
    val titulo: String get() = if (aula.isBlank()) codigo else "$codigo · $aula"

    /** Subtítulos y pasos de la ruta, igual que en la pantalla de resultado. */
    val lineas: List<String> get() = Orientacion.pasos(resultado)

    val totalPasos: Int get() = lineas.count { !Pasos.esSubtitulo(it) }

    val pasosCumplidos: Int get() = pasosHechos.size

    /** Ámbar y Verde se vuelven a evaluar a las dos semanas (lo indica Orientacion). */
    val fechaReevaluar: Long?
        get() = if (resultado.nivel == Nivel.AMBAR || resultado.nivel == Nivel.VERDE) {
            fecha + TimeUnit.DAYS.toMillis(DIAS_REEVALUAR)
        } else {
            null
        }

    /** true si la reevaluación ya venció o vence en los próximos 7 días. */
    fun porReevaluar(ahora: Long): Boolean {
        val limite = fechaReevaluar ?: return false
        return limite <= ahora + TimeUnit.DAYS.toMillis(7)
    }

    /**
     * Devuelve el caso con una nueva evaluación: la anterior pasa al historial
     * y los pasos se reinician, porque la ruta puede ser otra.
     */
    fun reevaluar(nuevo: Resultado, ahora: Long): Caso = copy(
        fecha = ahora,
        resultado = nuevo,
        pasosHechos = emptyMap(),
        historial = historial + Registro(fecha, resultado.nivel)
    )

    /** Motivo en pocas palabras, para la lista de casos. */
    val motivo: String
        get() = when (resultado.nivel) {
            Nivel.EMERGENCIA -> "Emergencia"
            Nivel.ROJO -> resultado.banderas.joinToString(", ") { RUTAS[it] ?: it }
            Nivel.AMBAR -> when {
                resultado.hayCrisis -> "Crisis de angustia"
                resultado.hayAcoso -> "Acoso entre compañeros"
                else -> senales(resultado.cantidadSenales)
            }
            Nivel.VERDE -> senales(resultado.cantidadSenales)
            Nivel.SIN_SENALES -> "Sin señales"
        }

    companion object {
        const val DIAS_REEVALUAR = 14L

        private val RUTAS = mapOf(
            "A1" to "Riesgo suicida",
            "A2" to "Autolesión",
            "A3" to "Violencia sexual",
            "A4" to "Violencia en casa",
            "A5" to "Violencia entre estudiantes",
            "A6" to "Violencia de un trabajador"
        )

        private fun senales(n: Int) = if (n == 1) "1 señal" else "$n señales"
    }
}

object Pasos {
    /** En Orientacion.pasos, las líneas en MAYÚSCULAS son subtítulos de cada ruta, no pasos. */
    fun esSubtitulo(linea: String): Boolean = linea == linea.uppercase()
}
