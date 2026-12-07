package com.example.mirea

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mirea.databinding.ActivityCapacitacionesBinding
import com.example.mirea.databinding.ItemCapacitacionBinding
import com.example.mirea.model.Capacitaciones

/** Capacitaciones breves: lista de temas. Al tocar uno se abre en su propia pantalla. */
class CapacitacionesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCapacitacionesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCapacitacionesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.barra.tvTituloBarra.setText(R.string.capacitaciones_titulo)
        binding.barra.btnVolverBarra.setOnClickListener { finish() }

        // Son 6 temas fijos: basta con agregarlos uno por uno (no hace falta RecyclerView).
        Capacitaciones.lista.forEachIndexed { posicion, tema ->
            val item = ItemCapacitacionBinding.inflate(layoutInflater, binding.contenedorTemas, false)
            item.tvTema.text = tema.titulo
            item.tvMinutos.text = getString(R.string.capacitaciones_minutos, tema.minutos)
            item.root.setOnClickListener { abrir(posicion) }
            binding.contenedorTemas.addView(item.root)
        }
    }

    /** Abre la pantalla de temas empezando en el que se tocó. */
    private fun abrir(posicion: Int) {
        startActivity(
            Intent(this, CapacitacionDetalleActivity::class.java)
                .putExtra(CapacitacionDetalleActivity.EXTRA_POSICION, posicion)
        )
    }
}
