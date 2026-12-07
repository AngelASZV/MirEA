package com.example.mirea

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mirea.databinding.ActivityGuiaBinding

/** Guía de primeros auxilios psicológicos: Observar, Escuchar y Conectar (OMS). Contenido fijo en el XML. */
class GuiaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGuiaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGuiaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.barra.tvTituloBarra.setText(R.string.guia_titulo)
        binding.barra.btnVolverBarra.setOnClickListener { finish() }

        binding.btnDirectorio.setOnClickListener {
            startActivity(Intent(this, DirectorioActivity::class.java))
        }
    }
}
