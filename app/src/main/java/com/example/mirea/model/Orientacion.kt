package com.example.mirea.model

/** Un número al que el docente puede llamar desde la pantalla de resultado. */
data class Contacto(val etiqueta: String, val telefono: String)
object Orientacion {

    fun titulo(nivel: Nivel): String = when (nivel) {
        Nivel.EMERGENCIA -> "Emergencia"
        Nivel.ROJO -> "Requiere actuar hoy"
        Nivel.AMBAR -> "Requiere atención esta semana"
        Nivel.VERDE -> "Mantener en observación"
        Nivel.SIN_SENALES -> "No se registraron señales"
    }

    fun descripcion(nivel: Nivel): String = when (nivel) {
        Nivel.EMERGENCIA -> "Hay peligro inmediato. Lo primero es la seguridad del estudiante."
        Nivel.ROJO -> "Marcaste al menos una situación grave. Sigue la ruta de abajo hoy mismo."
        Nivel.AMBAR -> "Hay señales que justifican conversar con el estudiante y coordinar apoyo."
        Nivel.VERDE -> "Hay pocas señales y no persisten. Conviene observar y volver a evaluar en dos semanas."
        Nivel.SIN_SENALES -> "Por ahora no hay señales de alerta. Puedes repetir la evaluación cuando lo necesites."
    }

    fun pasos(r: Resultado): List<String> = when (r.nivel) {
        Nivel.EMERGENCIA -> listOf(
            "No dejes solo al estudiante.",
            "Si puedes hacerlo sin riesgo para ti, aleja el objeto con el que podría dañarse.",
            "Avisa de inmediato al director o a otro adulto del colegio.",
            "Llama a emergencias con los botones de abajo.",
            "Cuando esté a salvo, vuelve a hacer la evaluación para seguir la ruta que corresponda."
        )
        Nivel.ROJO -> pasosRojo(r)
        Nivel.AMBAR -> pasosAmbar(r)
        Nivel.VERDE -> listOf(
            "Busca un momento para conversar con el estudiante.",
            "Mantén la observación y vuelve a evaluar en dos semanas.",
            "Revisa la microcapacitación sobre señales de alerta."
        )
        Nivel.SIN_SENALES -> listOf(
            "Revisa las microcapacitaciones para reconocer señales de alerta a tiempo."
        )
    }

    private fun pasosRojo(r: Resultado): List<String> {
        val pasos = mutableListOf<String>()

        if ("A1" in r.banderas || "A2" in r.banderas) {
            pasos += "RIESGO SUICIDA O AUTOLESIÓN"
            pasos += "Llévalo a un lugar tranquilo y escucha sin interrumpir ni juzgar."
            pasos += "Pregúntale de forma directa si está pensando en suicidarse. Preguntar no le mete la idea."
            pasos += "No le preguntes por qué. Aleja objetos con los que pueda dañarse."
            pasos += "No lo dejes solo ni le prometas guardar el secreto."
            pasos += "Avisa hoy al director y a la familia. La derivación a un profesional es obligatoria, aunque se haya calmado."
        }
        if ("A3" in r.banderas) {
            pasos += "VIOLENCIA SEXUAL"
            pasos += "No juzgues su testimonio, no lo interrogues ni le pidas que repita el relato."
            pasos += "Informa al director de inmediato."
            pasos += "El director orienta a la familia para denunciar ante la Policía o la Fiscalía y llevarlo al centro de salud dentro de 24 horas. Si la familia no denuncia, denuncia el director."
        }
        if ("A4" in r.banderas) {
            pasos += "VIOLENCIA EN CASA"
            pasos += "Informa al director hoy mismo."
            pasos += "El director avisa al familiar que no esté involucrado y hace la denuncia el mismo día."
            pasos += "Luego se deriva al Centro Emergencia Mujer. La Línea 100 orienta sobre cómo denunciar."
        }
        if ("A5" in r.banderas) {
            pasos += "VIOLENCIA ENTRE ESTUDIANTES CON LESIONES O ARMAS"
            pasos += "Sepáralos sin confrontar al agresor con el agredido y asegura la atención del herido."
            pasos += "Informa al director y al responsable de convivencia."
            pasos += "En 24 horas: centro de salud y comunicación a la Policía o la Fiscalía. Se registra en el Libro de Incidencias y en SíseVe."
        }
        if ("A6" in r.banderas) {
            pasos += "VIOLENCIA DE UN TRABAJADOR DEL COLEGIO"
            pasos += "Informa al director. Si el involucrado es un directivo, comunícalo a la UGEL."
            pasos += "En 24 horas: acta de denuncia y comunicación a la Policía o la Fiscalía y a la UGEL. Se registra en SíseVe."
        }
        if (r.recordarViolencia) {
            pasos += "TEN EN CUENTA"
            pasos += "Las autolesiones y las ideas suicidas también pueden ser señal de que el estudiante sufre violencia. Mantente atento a otros indicios."
        }
        return pasos
    }

    private fun pasosAmbar(r: Resultado): List<String> {
        val pasos = mutableListOf<String>()
        if (r.hayCrisis) {
            pasos += "Durante la crisis: quédate con el estudiante, háblale con voz serena e invítalo a respirar lento y profundo."
        }
        pasos += "Conversa con el estudiante en un lugar privado. Escucha sin interrumpir ni minimizar lo que siente."
        pasos += "Informa al tutor o al coordinador de tutoría."
        pasos += "Coordina con la familia."
        if (r.hayAcoso) {
            pasos += "Hay señales de acoso: informa al director y al responsable de convivencia dentro de 48 horas para registrar el caso en el Libro de Incidencias y en SíseVe."
        }
        pasos += "Sugiere atención en salud: Línea 113 o Centro de Salud Mental Comunitaria."
        pasos += "Registra el caso y vuelve a evaluar en dos semanas."
        return pasos
    }

    fun contactos(r: Resultado): List<Contacto> = when (r.nivel) {
        Nivel.EMERGENCIA -> listOf(
            Contacto("Policía", "105"),
            Contacto("Bomberos", "116"),
            Contacto("Línea 113 Salud", "113")
        )
        Nivel.ROJO -> {
            val lista = mutableListOf(Contacto("Línea 113 Salud", "113"))
            if (r.banderas.any { it == "A3" || it == "A4" || it == "A6" }) {
                lista += Contacto("Línea 100 (violencia)", "100")
            }
            if (r.banderas.any { it == "A3" || it == "A5" || it == "A6" }) {
                lista += Contacto("Policía", "105")
            }
            lista
        }
        Nivel.AMBAR -> listOf(Contacto("Línea 113 Salud", "113"))
        else -> emptyList()
    }
}
