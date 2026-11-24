package com.example.mirea

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mirea.databinding.ActivityPendienteBinding

/**
 * Módulo pendiente: Directorio de derivación.
 * Quien se encargue de este módulo crea su propio layout y reemplaza este contenido.
 */
class DirectorioActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityPendienteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvTitulo.text = "Directorio de derivación"
        binding.btnVolver.setOnClickListener { finish() }
    }
}
