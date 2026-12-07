package com.example.mirea

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.mirea.databinding.ActivityDirectorioBinding
import com.example.mirea.databinding.ItemServicioBinding
import com.example.mirea.model.Categoria
import com.example.mirea.model.Directorio
import com.google.android.material.chip.Chip

/** Directorio de ayuda: líneas y servicios, con filtro por tipo y botón para llamar. */
class DirectorioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDirectorioBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDirectorioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.barra.tvTituloBarra.setText(R.string.directorio_titulo)
        binding.barra.btnVolverBarra.setOnClickListener { finish() }

        // Un chip por filtro: "Todos" (categoría null) y uno por cada categoría.
        agregarFiltro(getString(R.string.directorio_todos), null, marcado = true)
        Categoria.entries.forEach { agregarFiltro(it.titulo, it, marcado = false) }

        mostrar(null)
    }

    private fun agregarFiltro(texto: String, categoria: Categoria?, marcado: Boolean) {
        val chip = layoutInflater.inflate(R.layout.item_filtro, binding.grupoFiltros, false) as Chip
        chip.text = texto
        chip.isChecked = marcado
        chip.setOnClickListener { mostrar(categoria) }
        binding.grupoFiltros.addView(chip)
    }

    /** Vuelve a llenar la lista con los servicios de la categoría elegida. */
    private fun mostrar(categoria: Categoria?) {
        binding.contenedorServicios.removeAllViews()

        Directorio.filtrar(categoria).forEach { servicio ->
            val item = ItemServicioBinding.inflate(layoutInflater, binding.contenedorServicios, false)
            item.tvNombre.text = servicio.nombre
            item.tvDetalle.text = servicio.detalle

            when {
                servicio.telefono != null -> {
                    item.btnAccion.setText(R.string.directorio_llamar)
                    item.btnAccion.contentDescription = getString(R.string.directorio_llamar_a, servicio.nombre)
                    item.btnAccion.setOnClickListener { marcar(servicio.telefono) }
                }
                servicio.web != null -> {
                    item.btnAccion.setText(R.string.directorio_abrir)
                    item.btnAccion.contentDescription = getString(R.string.directorio_abrir_a, servicio.nombre)
                    item.btnAccion.setOnClickListener { abrirWeb(servicio.web) }
                }
                else -> item.btnAccion.visibility = View.GONE
            }
            binding.contenedorServicios.addView(item.root)
        }
    }
}
