package com.example.mirea

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.mirea.databinding.ActivityCasosBinding
import com.example.mirea.databinding.ItemCasoBinding
import com.example.mirea.datos.CasosRepositorio
import com.example.mirea.datos.Formato
import com.example.mirea.model.Caso
import com.example.mirea.model.Nivel

/** Mis casos: resumen por nivel, aviso de reevaluación y lista de casos guardados en el celular. */
class CasosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCasosBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCasosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.barra.tvTituloBarra.setText(R.string.casos_titulo)
        binding.barra.btnVolverBarra.setOnClickListener { finish() }

        binding.btnNueva.setOnClickListener {
            startActivity(Intent(this, EvaluacionActivity::class.java))
        }
    }

    /** Se recarga cada vez que la pantalla vuelve a verse (por ejemplo, al volver del detalle). */
    override fun onResume() {
        super.onResume()
        mostrar(CasosRepositorio(this).todos())
    }

    private fun mostrar(casos: List<Caso>) {
        val ahora = System.currentTimeMillis()

        // Resumen por nivel. Emergencia se cuenta junto con Rojo.
        binding.tvTotalRojo.text = casos.count {
            it.resultado.nivel == Nivel.ROJO || it.resultado.nivel == Nivel.EMERGENCIA
        }.toString()
        binding.tvTotalAmbar.text = casos.count { it.resultado.nivel == Nivel.AMBAR }.toString()
        binding.tvTotalVerde.text = casos.count { it.resultado.nivel == Nivel.VERDE }.toString()

        val pendientes = casos.count { it.porReevaluar(ahora) }
        binding.avisoReevaluar.visibility = if (pendientes > 0) View.VISIBLE else View.GONE
        binding.tvReevaluar.text = getString(R.string.casos_por_reevaluar, pendientes)

        binding.tvVacio.visibility = if (casos.isEmpty()) View.VISIBLE else View.GONE

        binding.contenedorCasos.removeAllViews()
        casos.forEach { binding.contenedorCasos.addView(tarjeta(it)) }
    }

    /** Tarjeta de un caso: título, etiqueta del nivel (color + texto) y resumen. Al tocarla abre el detalle. */
    private fun tarjeta(caso: Caso): View {
        val item = ItemCasoBinding.inflate(layoutInflater, binding.contenedorCasos, false)
        item.tvCodigo.text = caso.titulo
        item.tvEtiqueta.text = nombreDeNivel(caso.resultado.nivel)
        item.tvEtiqueta.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(this, colorDeNivel(caso.resultado.nivel)))
        item.tvResumen.text = resumen(caso)

        item.root.setOnClickListener {
            startActivity(
                Intent(this, CasoDetalleActivity::class.java)
                    .putExtra(CasoDetalleActivity.EXTRA_ID, caso.id)
            )
        }
        return item.root
    }

    /**
     * Ejemplos:
     * "Violencia en casa · 12 nov · 1 de 4 pasos cumplidos"
     * "3 señales · 4 nov · Reevaluar el 18 nov · Antes: Ámbar"
     */
    private fun resumen(caso: Caso): String {
        val partes = mutableListOf(caso.motivo, Formato.fecha(caso.fecha))

        val reevaluar = caso.fechaReevaluar
        if (reevaluar != null) {
            partes += getString(R.string.casos_reevaluar_el, Formato.fecha(reevaluar))
        } else {
            partes += getString(R.string.casos_pasos, caso.pasosCumplidos, caso.totalPasos)
        }

        // Si se reevaluó, muestra el nivel de la evaluación anterior para ver el cambio.
        val anterior = caso.historial.lastOrNull()
        if (anterior != null) {
            partes += getString(R.string.casos_antes, nombreDeNivel(anterior.nivel))
        }
        return partes.joinToString(" · ")
    }
}
