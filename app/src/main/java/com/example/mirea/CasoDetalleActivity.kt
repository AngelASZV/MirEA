package com.example.mirea

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.mirea.databinding.ActivityCasoDetalleBinding
import com.example.mirea.databinding.ItemHistorialBinding
import com.example.mirea.databinding.ItemPasoBinding
import com.example.mirea.datos.CasosRepositorio
import com.example.mirea.datos.Formato
import com.example.mirea.model.Caso
import com.example.mirea.model.Orientacion
import com.example.mirea.model.Pasos
import com.example.mirea.model.Registro
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Detalle de un caso: pasos de su ruta con casilla y hora, historial, reevaluar y eliminar. */
class CasoDetalleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCasoDetalleBinding
    private lateinit var repositorio: CasosRepositorio
    private lateinit var caso: Caso

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCasoDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        repositorio = CasosRepositorio(this)

        binding.barra.btnVolverBarra.setOnClickListener { finish() }

        binding.btnReevaluar.setOnClickListener {
            startActivity(
                Intent(this, EvaluacionActivity::class.java)
                    .putExtra(ResultadoActivity.EXTRA_CASO_ID, caso.id)
            )
        }
        binding.btnEliminar.setOnClickListener { confirmarEliminar() }
    }

    /** Se recarga cada vez que la pantalla vuelve a verse, por ejemplo después de una reevaluación. */
    override fun onResume() {
        super.onResume()
        val encontrado = repositorio.obtener(intent.getLongExtra(EXTRA_ID, -1))
        if (encontrado == null) {
            finish() // el caso ya no existe
            return
        }
        caso = encontrado

        mostrarCabecera()
        mostrarPasos()
        mostrarHistorial()
    }

    /** Cabecera: color + título del nivel + motivo + fechas. */
    private fun mostrarCabecera() {
        binding.barra.tvTituloBarra.text = caso.titulo

        binding.cabeceraNivel.setBackgroundColor(ContextCompat.getColor(this, colorDeNivel(caso.resultado.nivel)))
        binding.tvNivel.text = Orientacion.titulo(caso.resultado.nivel)
        binding.tvMotivo.text = caso.motivo

        var fechas = getString(R.string.detalle_evaluado_el, Formato.fecha(caso.fecha))
        val reevaluar = caso.fechaReevaluar
        if (reevaluar != null) {
            fechas += " · " + getString(R.string.casos_reevaluar_el, Formato.fecha(reevaluar))
        }
        binding.tvFechas.text = fechas
    }

    // ---------- Pasos ----------

    private fun mostrarPasos() {
        binding.contenedorPasos.removeAllViews()
        actualizarAvance()

        caso.lineas.forEachIndexed { indice, linea ->
            if (Pasos.esSubtitulo(linea)) {
                binding.contenedorPasos.addView(subtitulo(linea))
            } else {
                binding.contenedorPasos.addView(paso(indice, linea))
            }
        }
    }

    /** Un paso con casilla. Al marcarlo se guarda la hora; al desmarcarlo se borra. */
    private fun paso(indice: Int, texto: String): View {
        val item = ItemPasoBinding.inflate(layoutInflater, binding.contenedorPasos, false)
        item.cbPaso.text = texto
        pintarPaso(item, caso.pasosHechos[indice])

        item.cbPaso.setOnCheckedChangeListener { _, marcado ->
            val hechos = caso.pasosHechos.toMutableMap()
            if (marcado) {
                hechos[indice] = System.currentTimeMillis()
            } else {
                hechos.remove(indice)
            }
            caso = caso.copy(pasosHechos = hechos)
            repositorio.guardar(caso)

            pintarPaso(item, hechos[indice])
            actualizarAvance()
        }
        return item.root
    }

    /** Paso cumplido: fondo verde y hora. Pendiente: fondo neutro y sin hora. */
    private fun pintarPaso(item: ItemPasoBinding, hora: Long?) {
        val hecho = hora != null
        item.cbPaso.isChecked = hecho
        item.root.setBackgroundResource(if (hecho) R.drawable.bg_paso_hecho else R.drawable.bg_paso)
        item.tvHora.text = if (hora != null) Formato.hora(hora) else ""
        item.tvHora.visibility = if (hecho) View.VISIBLE else View.GONE
    }

    private fun actualizarAvance() {
        binding.tvAvance.text = getString(R.string.casos_pasos, caso.pasosCumplidos, caso.totalPasos)
    }

    private fun subtitulo(texto: String): TextView {
        val tv = TextView(this)
        tv.text = texto
        tv.textSize = 14f
        tv.setTypeface(tv.typeface, Typeface.BOLD)
        tv.setTextColor(ContextCompat.getColor(this, R.color.mirea_texto_secundario))
        tv.setPadding(0, dp(16), 0, 0)
        return tv
    }

    // ---------- Historial ----------

    /** Muestra la evaluación actual y las anteriores, de la más reciente a la más antigua. */
    private fun mostrarHistorial() {
        binding.contenedorHistorial.removeAllViews()

        // Sin reevaluaciones no hay nada que comparar: se oculta la sección.
        val hayHistorial = caso.historial.isNotEmpty()
        binding.tvHistorialTitulo.visibility = if (hayHistorial) View.VISIBLE else View.GONE
        binding.contenedorHistorial.visibility = if (hayHistorial) View.VISIBLE else View.GONE
        if (!hayHistorial) return

        val actual = Registro(caso.fecha, caso.resultado.nivel)
        val registros = (caso.historial + actual).reversed()

        registros.forEachIndexed { i, registro ->
            val item = ItemHistorialBinding.inflate(layoutInflater, binding.contenedorHistorial, false)
            val fecha = Formato.fecha(registro.fecha)
            item.tvFecha.text = if (i == 0) getString(R.string.detalle_actual, fecha) else fecha
            item.tvEtiqueta.text = nombreDeNivel(registro.nivel)
            item.tvEtiqueta.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(this, colorDeNivel(registro.nivel)))
            binding.contenedorHistorial.addView(item.root)
        }
    }

    // ---------- Eliminar ----------

    private fun confirmarEliminar() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.detalle_eliminar_pregunta)
            .setMessage(R.string.detalle_eliminar_texto)
            .setNegativeButton(R.string.guardar_cancelar, null)
            .setPositiveButton(R.string.detalle_eliminar_ok) { _, _ ->
                repositorio.eliminar(caso.id)
                finish()
            }
            .show()
    }

    companion object {
        const val EXTRA_ID = "caso_id"
    }
}
