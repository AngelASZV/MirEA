package com.example.mirea

import android.content.DialogInterface
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.mirea.databinding.ActivityResultadoBinding
import com.example.mirea.databinding.DialogGuardarCasoBinding
import com.example.mirea.datos.CasosRepositorio
import com.example.mirea.model.Caso
import com.example.mirea.model.Contacto
import com.example.mirea.model.Nivel
import com.example.mirea.model.Orientacion
import com.example.mirea.model.Pasos
import com.example.mirea.model.Reglas
import com.example.mirea.model.Resultado
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Muestra el nivel de alerta, los pasos a seguir y los números de ayuda. Permite guardar el caso. */
class ResultadoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultadoBinding
    private lateinit var resultado: Resultado

    /** Si viene de "Volver a evaluar", el id del caso; si no, SIN_CASO. */
    private var casoId = SIN_CASO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultadoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Las respuestas llegan desde EvaluacionActivity; aquí se aplican las reglas.
        val si = intent.getStringArrayListExtra(EXTRA_SI) ?: arrayListOf()
        resultado = Reglas.evaluar(si.toSet())
        casoId = intent.getLongExtra(EXTRA_CASO_ID, SIN_CASO)

        mostrarNivel()
        mostrarPasos()
        mostrarContactos()
        configurarBotones()
    }

    /** Cabecera: color + ícono + texto (nunca solo color). */
    private fun mostrarNivel() {
        binding.tarjetaNivel.setCardBackgroundColor(ContextCompat.getColor(this, colorDeNivel(resultado.nivel)))
        binding.tvNivel.text = Orientacion.titulo(resultado.nivel)
        binding.tvDescripcion.text = Orientacion.descripcion(resultado.nivel)
        binding.ivNivel.visibility =
            if (resultado.nivel == Nivel.SIN_SENALES || resultado.nivel == Nivel.VERDE) View.GONE else View.VISIBLE
    }

    /** Pasos numerados. Las líneas en MAYÚSCULAS son subtítulos y reinician la numeración. */
    private fun mostrarPasos() {
        var numero = 0
        binding.tvPasos.text = Orientacion.pasos(resultado).joinToString("\n\n") { linea ->
            if (Pasos.esSubtitulo(linea)) {
                numero = 0
                linea
            } else {
                numero++
                "$numero. $linea"
            }
        }
    }

    /** Un botón por cada número de ayuda: el primero relleno, el resto con borde. */
    private fun mostrarContactos() {
        val color = ContextCompat.getColor(this, colorDeNivel(resultado.nivel))
        Orientacion.contactos(resultado).forEachIndexed { i, contacto ->
            agregarBotonLlamada(contacto, color, principal = i == 0)
        }
    }

    private fun configurarBotones() {
        // Guardar: no aparece si no hay señales. En una reevaluación dice "Actualizar caso".
        binding.btnGuardar.visibility = if (resultado.nivel == Nivel.SIN_SENALES) View.GONE else View.VISIBLE
        if (casoId != SIN_CASO) binding.btnGuardar.setText(R.string.actualizar_caso)
        binding.btnGuardar.setOnClickListener {
            if (casoId == SIN_CASO) pedirDatosDelCaso() else actualizarCaso()
        }

        binding.btnMasGrave.visibility =
            if (resultado.nivel == Nivel.EMERGENCIA || resultado.nivel == Nivel.ROJO) View.GONE else View.VISIBLE
        binding.btnMasGrave.setOnClickListener {
            // Repite la evaluación; si era una reevaluación, conserva el caso.
            startActivity(Intent(this, EvaluacionActivity::class.java).putExtra(EXTRA_CASO_ID, casoId))
            finish()
        }

        binding.btnMenu.setOnClickListener { finish() }
    }

    // ---------- Guardar ----------

    /** Caso nuevo: pide un código interno (sin nombres ni DNI) y lo guarda en el celular. */
    private fun pedirDatosDelCaso() {
        val dialogo = DialogGuardarCasoBinding.inflate(layoutInflater)

        val alerta = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.guardar_titulo)
            .setView(dialogo.root)
            .setNegativeButton(R.string.guardar_cancelar, null)
            .setPositiveButton(R.string.guardar_caso, null) // el clic se maneja abajo para poder validar
            .show()

        alerta.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val codigo = dialogo.etCodigo.text.toString().trim().uppercase()
            if (codigo.isEmpty()) {
                dialogo.campoCodigo.error = getString(R.string.guardar_error_codigo)
                return@setOnClickListener
            }
            val ahora = System.currentTimeMillis()
            val caso = Caso(
                id = ahora,
                codigo = codigo,
                aula = dialogo.etAula.text.toString().trim(),
                fecha = ahora,
                resultado = resultado
            )
            CasosRepositorio(this).guardar(caso)
            alerta.dismiss()
            alGuardar(nuevo = true)
        }
    }

    /** Reevaluación: la evaluación anterior pasa al historial del mismo caso. */
    private fun actualizarCaso() {
        val repositorio = CasosRepositorio(this)
        val caso = repositorio.obtener(casoId)
        if (caso != null) {
            repositorio.guardar(caso.reevaluar(resultado, System.currentTimeMillis()))
        }
        alGuardar(nuevo = false)
    }

    /**
     * Después de guardar:
     * - Rojo o Emergencia: pantalla de autocuidado del docente.
     * - Caso nuevo Ámbar o Verde: lista de casos.
     * - Reevaluación Ámbar o Verde: vuelve al detalle del caso, que ya muestra el cambio.
     */
    private fun alGuardar(nuevo: Boolean) {
        Toast.makeText(this, R.string.guardar_ok, Toast.LENGTH_SHORT).show()

        if (resultado.nivel == Nivel.EMERGENCIA || resultado.nivel == Nivel.ROJO) {
            startActivity(
                Intent(this, AutocuidadoActivity::class.java)
                    .putExtra(AutocuidadoActivity.EXTRA_DESDE_GUARDAR, true)
            )
        } else if (nuevo) {
            // CLEAR_TOP: si "Mis casos" ya estaba abierta, vuelve a ella en vez de abrir otra copia.
            startActivity(
                Intent(this, CasosActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            )
        }
        finish()
    }

    // ---------- Botones de llamada ----------

    private fun agregarBotonLlamada(contacto: Contacto, color: Int, principal: Boolean) {
        val blanco = ContextCompat.getColor(this, R.color.mirea_blanco)
        val boton = MaterialButton(this) // toma el estilo MirEA.Boton del tema (píldora de 56dp)
        boton.text = getString(R.string.resultado_llamar, contacto.etiqueta, contacto.telefono)
        boton.setIconResource(R.drawable.ic_telefono)
        boton.iconGravity = MaterialButton.ICON_GRAVITY_TEXT_START

        if (principal) {
            boton.backgroundTintList = ColorStateList.valueOf(color)
            boton.setTextColor(blanco)
            boton.iconTint = ColorStateList.valueOf(blanco)
        } else {
            boton.backgroundTintList = ColorStateList.valueOf(blanco)
            boton.strokeColor = ColorStateList.valueOf(color)
            boton.strokeWidth = dp(2)
            boton.setTextColor(color)
            boton.iconTint = ColorStateList.valueOf(color)
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        if (!principal) params.topMargin = dp(12)
        boton.layoutParams = params

        boton.setOnClickListener { marcar(contacto.telefono) }
        binding.contenedorContactos.addView(boton)
    }

    companion object {
        const val EXTRA_SI = "respuestas_si"
        const val EXTRA_CASO_ID = "caso_id"
        const val SIN_CASO = -1L
    }
}
