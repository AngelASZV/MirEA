package com.example.mirea

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.mirea.databinding.ActivityResultadoBinding
import com.example.mirea.model.Contacto
import com.example.mirea.model.Nivel
import com.example.mirea.model.Orientacion
import com.example.mirea.model.Reglas
import com.google.android.material.button.MaterialButton

/** Muestra el nivel de alerta, los pasos a seguir y los números de ayuda. */
class ResultadoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultadoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultadoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Las respuestas llegan desde EvaluacionActivity; aquí se aplican las reglas.
        val si = intent.getStringArrayListExtra(EXTRA_SI) ?: arrayListOf()
        val resultado = Reglas.evaluar(si.toSet())

        // Nivel: color + ícono + texto.
        binding.tarjetaNivel.setCardBackgroundColor(ContextCompat.getColor(this, colorDe(resultado.nivel)))
        binding.tvNivel.text = Orientacion.titulo(resultado.nivel)
        binding.tvDescripcion.text = Orientacion.descripcion(resultado.nivel)
        binding.ivNivel.visibility =
            if (resultado.nivel == Nivel.SIN_SENALES || resultado.nivel == Nivel.VERDE) View.GONE else View.VISIBLE

        // Pasos numerados. Las líneas en MAYÚSCULAS son subtítulos de cada ruta.
        var numero = 0
        binding.tvPasos.text = Orientacion.pasos(resultado).joinToString("\n\n") { linea ->
            if (linea == linea.uppercase()) {
                numero = 0
                linea
            } else {
                numero++
                "$numero. $linea"
            }
        }

        // Un botón por cada número de ayuda.
        Orientacion.contactos(resultado).forEach { agregarBotonLlamada(it) }

        binding.btnMasGrave.visibility =
            if (resultado.nivel == Nivel.EMERGENCIA || resultado.nivel == Nivel.ROJO) View.GONE else View.VISIBLE
        binding.btnMasGrave.setOnClickListener {
            startActivity(Intent(this, EvaluacionActivity::class.java))
            finish()
        }

        binding.btnMenu.setOnClickListener { finish() }
    }

    private fun colorDe(nivel: Nivel): Int = when (nivel) {
        Nivel.EMERGENCIA -> R.color.nivel_emergencia
        Nivel.ROJO -> R.color.nivel_rojo
        Nivel.AMBAR -> R.color.nivel_ambar
        Nivel.VERDE -> R.color.nivel_verde
        Nivel.SIN_SENALES -> R.color.nivel_neutro
    }

    private fun agregarBotonLlamada(contacto: Contacto) {
        val boton = MaterialButton(this)
        boton.text = getString(R.string.resultado_llamar, contacto.etiqueta, contacto.telefono)
        boton.minHeight = resources.getDimensionPixelSize(R.dimen.alto_boton)
        boton.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        boton.setOnClickListener {
            // ACTION_DIAL abre el marcador con el número puesto. No necesita permisos.
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contacto.telefono}")))
        }
        binding.contenedorContactos.addView(boton)
    }

    companion object {
        const val EXTRA_SI = "respuestas_si"
    }
}
