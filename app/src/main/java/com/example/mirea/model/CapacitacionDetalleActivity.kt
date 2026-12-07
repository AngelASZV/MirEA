package com.example.mirea

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.mirea.adaptadores.CapacitacionesAdapter
import com.example.mirea.databinding.ActivityCapacitacionDetalleBinding
import com.example.mirea.model.Capacitaciones

/**
 * Un tema de capacitación por pantalla (ViewPager2).
 * Se pasa al siguiente deslizando el dedo o con los botones; la flecha ← vuelve a la lista.
 */
class CapacitacionDetalleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCapacitacionDetalleBinding
    private val temas = Capacitaciones.lista

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCapacitacionDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.barra.tvTituloBarra.setText(R.string.capacitaciones_titulo)
        binding.barra.btnVolverBarra.setOnClickListener { finish() }

        // ViewPager2 necesita un Adapter, igual que un RecyclerView.
        binding.paginas.adapter = CapacitacionesAdapter(temas)

        // Empieza en el tema que se tocó en la lista. false = sin animación.
        val inicial = intent.getIntExtra(EXTRA_POSICION, 0)
        binding.paginas.setCurrentItem(inicial, false)

        // Cada vez que cambia la página (por deslizar o por botón) se actualizan el indicador y los botones.
        binding.paginas.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                actualizarNavegacion(position)
            }
        })
        actualizarNavegacion(inicial)

        binding.btnAnterior.setOnClickListener {
            binding.paginas.currentItem = binding.paginas.currentItem - 1
        }
        binding.btnSiguiente.setOnClickListener {
            val actual = binding.paginas.currentItem
            if (actual == temas.lastIndex) {
                finish() // en el último tema, "Terminar" vuelve a la lista
            } else {
                binding.paginas.currentItem = actual + 1
            }
        }
    }

    /** "Tema 2 de 6", oculta "Anterior" en el primero y cambia "Siguiente" por "Terminar" en el último. */
    private fun actualizarNavegacion(posicion: Int) {
        binding.tvIndicador.text = getString(R.string.capacitacion_indicador, posicion + 1, temas.size)
        binding.btnAnterior.isEnabled = posicion > 0
        binding.btnSiguiente.setText(
            if (posicion == temas.lastIndex) R.string.capacitacion_terminar else R.string.capacitacion_siguiente
        )
    }

    companion object {
        const val EXTRA_POSICION = "posicion"
    }
}
