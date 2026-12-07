package com.example.mirea

import android.app.Activity
import android.content.Intent
import android.net.Uri
import com.example.mirea.model.Nivel

// Funciones pequeñas que usan varias pantallas.

/** Color de cada nivel. Se usa en Resultado, Mis casos y el detalle del caso. */
fun colorDeNivel(nivel: Nivel): Int = when (nivel) {
    Nivel.EMERGENCIA -> R.color.nivel_emergencia
    Nivel.ROJO -> R.color.nivel_rojo
    Nivel.AMBAR -> R.color.nivel_ambar
    Nivel.VERDE -> R.color.nivel_verde
    Nivel.SIN_SENALES -> R.color.nivel_neutro
}

/** Nombre corto del nivel, para las etiquetas de color (el color siempre va con texto). */
fun nombreDeNivel(nivel: Nivel): String = when (nivel) {
    Nivel.EMERGENCIA -> "Emergencia"
    Nivel.ROJO -> "Rojo"
    Nivel.AMBAR -> "Ámbar"
    Nivel.VERDE -> "Verde"
    Nivel.SIN_SENALES -> "Sin señales"
}

/** Abre el marcador con el número escrito. ACTION_DIAL no necesita permisos: el docente decide si llama. */
fun Activity.marcar(telefono: String) {
    startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$telefono")))
}

/** Abre una página web en el navegador. */
fun Activity.abrirWeb(url: String) {
    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}

/** Convierte dp a píxeles, para medidas que se ponen desde Kotlin. */
fun Activity.dp(valor: Int): Int = (valor * resources.displayMetrics.density).toInt()
