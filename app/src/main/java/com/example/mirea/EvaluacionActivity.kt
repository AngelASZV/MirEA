package com.example.mirea

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.mirea.databinding.ActivityEvaluacionBinding
import com.example.mirea.model.Bloque
import com.example.mirea.model.Cuestionario

/**
 * Evaluación rápida: muestra una pregunta por pantalla.
 * Es una sola Activity; lo que cambia es el índice de la pregunta actual.
 */
class EvaluacionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEvaluacionBinding

    private val preguntas = Cuestionario.todas
    private var indice = 0

    // ids de las preguntas respondidas con Sí.
    private val respuestasSi = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEvaluacionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Si la pantalla se giró, recuperamos por dónde iba el docente.
        if (savedInstanceState != null) {
            indice = savedInstanceState.getInt(ESTADO_INDICE)
            respuestasSi.addAll(savedInstanceState.getStringArrayList(ESTADO_SI) ?: emptyList())
        }

        binding.btnSi.setOnClickListener { responder(true) }
        binding.btnNo.setOnClickListener { responder(false) }
        binding.btnAtras.setOnClickListener { retroceder() }
        binding.btnSalir.setOnClickListener { finish() }

        mostrarPregunta()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(ESTADO_INDICE, indice)
        outState.putStringArrayList(ESTADO_SI, respuestasSi)
    }

    private fun mostrarPregunta() {
        val pregunta = preguntas[indice]
        binding.tvBloque.text = pregunta.bloque.titulo
        binding.tvInstruccion.text = pregunta.bloque.instruccion
        binding.tvPregunta.text = pregunta.texto

        binding.progreso.max = preguntas.size
        binding.progreso.progress = indice + 1
        binding.tvProgreso.text = getString(R.string.eval_progreso, indice + 1, preguntas.size)

        binding.btnAtras.text =
            if (indice == 0) getString(R.string.eval_salir) else getString(R.string.eval_atras)
    }

    private fun responder(si: Boolean) {
        val pregunta = preguntas[indice]

        // Por si el docente retrocedió y cambia su respuesta.
        respuestasSi.remove(pregunta.id)
        if (si) respuestasSi.add(pregunta.id)

        // Emergencia: no se sigue preguntando.
        if (pregunta.id == "E1" && si) {
            terminar()
            return
        }

        indice++

        // El bloque de contexto solo tiene sentido si marcó alguna señal.
        val marcoSenales = Cuestionario.senales.any { it.id in respuestasSi }
        if (indice < preguntas.size && preguntas[indice].bloque == Bloque.CONTEXTO && !marcoSenales) {
            indice = preguntas.size
        }

        if (indice >= preguntas.size) terminar() else mostrarPregunta()
    }

    private fun retroceder() {
        if (indice == 0) {
            finish()
        } else {
            indice--
            mostrarPregunta()
        }
    }

    private fun terminar() {
        val intent = Intent(this, ResultadoActivity::class.java)
        intent.putStringArrayListExtra(ResultadoActivity.EXTRA_SI, respuestasSi)
        // Si es una reevaluación desde "Mis casos", pasa el id del caso para actualizarlo.
        intent.putExtra(ResultadoActivity.EXTRA_CASO_ID, casoId())
        startActivity(intent)
        finish()
    }

    /** Id del caso que se está reevaluando, o SIN_CASO si es una evaluación nueva. */
    private fun casoId(): Long = intent.getLongExtra(ResultadoActivity.EXTRA_CASO_ID, ResultadoActivity.SIN_CASO)

    companion object {
        private const val ESTADO_INDICE = "indice"
        private const val ESTADO_SI = "si"
    }
}
