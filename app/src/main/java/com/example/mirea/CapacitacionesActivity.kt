package com.example.mirea

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import com.example.mirea.databinding.ActivityCapacitacionesBinding
import com.example.mirea.databinding.ItemCapacitacionBinding
import com.example.mirea.model.Capacitaciones

/** Capacitaciones breves: temas que se abren y cierran al tocarlos. */
class CapacitacionesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCapacitacionesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCapacitacionesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.barra.tvTituloBarra.setText(R.string.capacitaciones_titulo)
        binding.barra.btnVolverBarra.setOnClickListener { finish() }

        Capacitaciones.lista.forEach { tema ->
            val item = ItemCapacitacionBinding.inflate(layoutInflater, binding.contenedorTemas, false)
            item.tvTema.text = tema.titulo
            item.tvMinutos.text = getString(R.string.capacitaciones_minutos, tema.minutos)
            item.tvContenido.text = tema.puntos.joinToString("\n\n") { "•  $it" }
            ViewCompat.setStateDescription(item.cabecera, getString(R.string.estado_cerrado))

            item.cabecera.setOnClickListener {
                val abrir = item.tvContenido.visibility != View.VISIBLE
                item.tvContenido.visibility = if (abrir) View.VISIBLE else View.GONE
                item.ivFlecha.rotation = if (abrir) 270f else 90f
                // TalkBack anuncia si el tema quedó abierto o cerrado.
                ViewCompat.setStateDescription(
                    item.cabecera,
                    getString(if (abrir) R.string.estado_abierto else R.string.estado_cerrado)
                )
            }
            binding.contenedorTemas.addView(item.root)
        }
    }
}
