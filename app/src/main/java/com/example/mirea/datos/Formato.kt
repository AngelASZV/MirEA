package com.example.mirea.datos

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Fechas y horas en español de Perú: "12 nov" y "10:42". */
object Formato {
    private val local = Locale.forLanguageTag("es-PE")

    fun fecha(millis: Long): String =
        SimpleDateFormat("d MMM", local).format(Date(millis)).replace(".", "")

    fun hora(millis: Long): String =
        SimpleDateFormat("HH:mm", local).format(Date(millis))
}
