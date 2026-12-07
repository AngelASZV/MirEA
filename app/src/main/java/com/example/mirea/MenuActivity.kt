package com.example.mirea

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.mirea.databinding.ActivityMenuBinding
import com.example.mirea.datos.CasosRepositorio
import com.google.firebase.auth.FirebaseAuth

// Menú principal: un botón por módulo
class MenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMenuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnEvaluacion.setOnClickListener {
            startActivity(Intent(this, EvaluacionActivity::class.java))
        }
        binding.btnGuia.setOnClickListener {
            startActivity(Intent(this, GuiaActivity::class.java))
        }
        binding.btnDirectorio.setOnClickListener {
            startActivity(Intent(this, DirectorioActivity::class.java))
        }
        binding.btnCapacitaciones.setOnClickListener {
            startActivity(Intent(this, CapacitacionesActivity::class.java))
        }
        binding.btnCasos.setOnClickListener {
            startActivity(Intent(this, CasosActivity::class.java))
        }

        // Ayuda urgente: va directo a la pantalla de emergencia, sin cuestionario.
        binding.btnEmergencia.setOnClickListener {
            val intent = Intent(this, ResultadoActivity::class.java)
            intent.putStringArrayListExtra(ResultadoActivity.EXTRA_SI, arrayListOf("E1"))
            startActivity(intent)
        }

        binding.btnCerrarSesion.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    /** Se ejecuta cada vez que el menú vuelve a mostrarse: actualiza el aviso de "Mis casos". */
    override fun onResume() {
        super.onResume()
        val ahora = System.currentTimeMillis()
        val pendientes = CasosRepositorio(this).todos().count { it.porReevaluar(ahora) }
        binding.tvCasosPendientes.visibility = if (pendientes > 0) View.VISIBLE else View.GONE
        binding.tvCasosPendientes.text = getString(R.string.menu_casos_pendientes, pendientes)
    }
}
