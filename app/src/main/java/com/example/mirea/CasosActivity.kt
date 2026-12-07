package com.example.mirea

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mirea.adaptadores.CasosAdapter
import com.example.mirea.databinding.ActivityCasosBinding
import com.example.mirea.datos.CasosRepositorio
import com.example.mirea.model.Caso
import com.example.mirea.model.Nivel

/** Mis casos: resumen por nivel, aviso de reevaluación y lista de casos (RecyclerView). */
class CasosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCasosBinding
    private lateinit var adapter: CasosAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCasosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.barra.tvTituloBarra.setText(R.string.casos_titulo)
        binding.barra.btnVolverBarra.setOnClickListener { finish() }

        // RecyclerView: un LayoutManager (lista vertical) y un Adapter (cómo se dibuja cada caso).
        adapter = CasosAdapter { caso -> abrirDetalle(caso) }
        binding.listaCasos.layoutManager = LinearLayoutManager(this)
        binding.listaCasos.adapter = adapter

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
        // Resumen por nivel. Emergencia se cuenta junto con Rojo.
        binding.tvTotalRojo.text = casos.count {
            it.resultado.nivel == Nivel.ROJO || it.resultado.nivel == Nivel.EMERGENCIA
        }.toString()
        binding.tvTotalAmbar.text = casos.count { it.resultado.nivel == Nivel.AMBAR }.toString()
        binding.tvTotalVerde.text = casos.count { it.resultado.nivel == Nivel.VERDE }.toString()

        val pendientes = casos.count { it.porReevaluar(System.currentTimeMillis()) }
        binding.avisoReevaluar.visibility = if (pendientes > 0) View.VISIBLE else View.GONE
        binding.tvReevaluar.text = getString(R.string.casos_por_reevaluar, pendientes)

        binding.tvVacio.visibility = if (casos.isEmpty()) View.VISIBLE else View.GONE
        adapter.actualizar(casos)
    }

    private fun abrirDetalle(caso: Caso) {
        startActivity(
            Intent(this, CasoDetalleActivity::class.java)
                .putExtra(CasoDetalleActivity.EXTRA_ID, caso.id)
        )
    }
}
