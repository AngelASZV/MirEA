package com.example.mirea.datos

import android.content.Context
import com.example.mirea.model.Caso
import com.example.mirea.model.Nivel
import com.example.mirea.model.Registro
import com.example.mirea.model.Resultado
import org.json.JSONArray
import org.json.JSONObject

/**
 * Guarda los casos en el propio celular (SharedPreferences, en formato JSON).
 * No usa internet ni una base de datos externa: funciona sin conexión y nada sale del teléfono.
 */
class CasosRepositorio(context: Context) {

    private val prefs = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)

    /** Todos los casos, del más reciente al más antiguo. */
    fun todos(): List<Caso> {
        val arreglo = JSONArray(prefs.getString(CLAVE, "[]"))
        val casos = mutableListOf<Caso>()
        for (i in 0 until arreglo.length()) {
            casos += desdeJson(arreglo.getJSONObject(i))
        }
        return casos.sortedByDescending { it.fecha }
    }

    fun obtener(id: Long): Caso? = todos().firstOrNull { it.id == id }

    /** Crea el caso o lo reemplaza si ya existe uno con el mismo id. */
    fun guardar(caso: Caso) {
        val casos = todos().filter { it.id != caso.id } + caso
        escribir(casos)
    }

    fun eliminar(id: Long) {
        escribir(todos().filter { it.id != id })
    }

    private fun escribir(casos: List<Caso>) {
        val arreglo = JSONArray()
        casos.forEach { arreglo.put(aJson(it)) }
        prefs.edit().putString(CLAVE, arreglo.toString()).apply()
    }

    // ---------- Conversión entre Caso y JSON ----------

    private fun aJson(caso: Caso): JSONObject {
        val pasos = JSONObject()
        caso.pasosHechos.forEach { (indice, hora) -> pasos.put(indice.toString(), hora) }

        val historial = JSONArray()
        caso.historial.forEach {
            historial.put(JSONObject().put("fecha", it.fecha).put("nivel", it.nivel.name))
        }

        val r = caso.resultado
        return JSONObject()
            .put("id", caso.id)
            .put("codigo", caso.codigo)
            .put("aula", caso.aula)
            .put("fecha", caso.fecha)
            .put("nivel", r.nivel.name)
            .put("banderas", JSONArray(r.banderas))
            .put("senales", r.cantidadSenales)
            .put("crisis", r.hayCrisis)
            .put("acoso", r.hayAcoso)
            .put("recordarViolencia", r.recordarViolencia)
            .put("pasos", pasos)
            .put("historial", historial)
    }

    private fun desdeJson(o: JSONObject): Caso {
        val banderasJson = o.getJSONArray("banderas")
        val banderas = (0 until banderasJson.length()).map { banderasJson.getString(it) }

        val pasosJson = o.getJSONObject("pasos")
        val pasos = mutableMapOf<Int, Long>()
        pasosJson.keys().forEach { clave -> pasos[clave.toInt()] = pasosJson.getLong(clave) }

        // optJSONArray: los casos guardados antes de existir el historial no lo tienen.
        val historialJson = o.optJSONArray("historial") ?: JSONArray()
        val historial = (0 until historialJson.length()).map {
            val registro = historialJson.getJSONObject(it)
            Registro(registro.getLong("fecha"), Nivel.valueOf(registro.getString("nivel")))
        }

        val resultado = Resultado(
            nivel = Nivel.valueOf(o.getString("nivel")),
            banderas = banderas,
            cantidadSenales = o.getInt("senales"),
            hayCrisis = o.getBoolean("crisis"),
            hayAcoso = o.getBoolean("acoso"),
            recordarViolencia = o.getBoolean("recordarViolencia")
        )
        return Caso(
            id = o.getLong("id"),
            codigo = o.getString("codigo"),
            aula = o.optString("aula", ""),
            fecha = o.getLong("fecha"),
            resultado = resultado,
            pasosHechos = pasos,
            historial = historial
        )
    }

    companion object {
        private const val ARCHIVO = "mirea_casos"
        private const val CLAVE = "casos"
    }
}
