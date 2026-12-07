package com.example.mirea

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mirea.databinding.ActivityAutocuidadoBinding

/** Autocuidado del docente. Aparece después de guardar un caso Rojo o de Emergencia. */
class AutocuidadoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAutocuidadoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAutocuidadoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val desdeGuardar = intent.getBooleanExtra(EXTRA_DESDE_GUARDAR, false)
        binding.tvTitulo.setText(
            if (desdeGuardar) R.string.autocuidado_titulo_guardado else R.string.autocuidado_titulo
        )

        binding.btnLlamar113.setOnClickListener { marcar("113") }
        binding.btnInicio.setOnClickListener { finish() }
    }

    companion object {
        const val EXTRA_DESDE_GUARDAR = "desde_guardar"
    }
}
