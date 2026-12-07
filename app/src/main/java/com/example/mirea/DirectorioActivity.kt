package com.example.mirea

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mirea.adaptadores.ServiciosAdapter
import com.example.mirea.databinding.ActivityDirectorioBinding
import com.example.mirea.model.Categoria
import com.example.mirea.model.Directorio
import com.google.android.material.chip.Chip

/** Directorio de ayuda: líneas y servicios (RecyclerView), con filtro por tipo y botón para llamar. */
class DirectorioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDirectorioBinding
    private lateinit var adapter: ServiciosAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDirectorioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.barra.tvTituloBarra.setText(R.string.directorio_titulo)
        binding.barra.btnVolverBarra.setOnClickListener { finish() }

        // RecyclerView: lista vertical; el Adapter recibe qué hacer al llamar o abrir una web.
        adapter = ServiciosAdapter(
            alLlamar = { telefono -> marcar(telefono) },
            alAbrir = { url -> abrirWeb(url) }
        )
        binding.listaServicios.layoutManager = LinearLayoutManager(this)
        binding.listaServicios.adapter = adapter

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

    /** Muestra los servicios de la categoría elegida (null = todos). */
    private fun mostrar(categoria: Categoria?) {
        adapter.actualizar(Directorio.filtrar(categoria))
    }
}
