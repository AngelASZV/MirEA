package com.example.mirea.model

enum class Categoria(val titulo: String) {
    SALUD_MENTAL("Salud mental"),
    VIOLENCIA("Violencia"),
    EMERGENCIA("Emergencias")
}

/**
 * Un servicio del directorio. Puede tener teléfono, página web o ninguno de los dos
 * (en ese caso solo se muestra la orientación).
 */
data class Servicio(
    val nombre: String,
    val detalle: String,
    val categoria: Categoria,
    val telefono: String? = null,
    val web: String? = null
)

/**
 * Directorio de ayuda. Los servicios con dirección propia (Centro de Salud Mental Comunitaria,
 * Centro Emergencia Mujer) dependen del distrito del colegio: se agregan aquí cuando se tengan los datos.
 */
object Directorio {

    val servicios = listOf(
        Servicio(
            "Línea 113 Salud, opción 5",
            "Orientación psicológica gratuita · 24 horas",
            Categoria.SALUD_MENTAL, telefono = "113"
        ),
        Servicio(
            "Centro de Salud Mental Comunitaria",
            "Atención psicológica gratuita. En la Línea 113 te indican el más cercano al colegio.",
            Categoria.SALUD_MENTAL
        ),
        Servicio(
            "Línea 100",
            "Violencia familiar o sexual · 24 horas",
            Categoria.VIOLENCIA, telefono = "100"
        ),
        Servicio(
            "Línea 1810",
            "Niñas, niños y adolescentes en riesgo · 24 horas",
            Categoria.VIOLENCIA, telefono = "1810"
        ),
        Servicio(
            "Centro Emergencia Mujer",
            "Atención a víctimas de violencia. La Línea 100 te indica el más cercano.",
            Categoria.VIOLENCIA
        ),
        Servicio(
            "SíseVe",
            "Reporte de casos de violencia escolar del Minedu",
            Categoria.VIOLENCIA, web = "https://www.siseve.pe"
        ),
        Servicio(
            "Policía Nacional",
            "Emergencias · 24 horas",
            Categoria.EMERGENCIA, telefono = "105"
        ),
        Servicio(
            "Bomberos",
            "Emergencias médicas y rescate · 24 horas",
            Categoria.EMERGENCIA, telefono = "116"
        )
    )

    /** null = todas las categorías. */
    fun filtrar(categoria: Categoria?): List<Servicio> =
        if (categoria == null) servicios else servicios.filter { it.categoria == categoria }
}
