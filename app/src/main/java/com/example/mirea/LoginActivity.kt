package com.example.mirea

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.mirea.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

// Pantalla de inicio de sesión con correo y contraseña
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (auth.currentUser != null) {
            irAlMenu()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnIngresar.setOnClickListener { ingresar() }
    }

    private fun ingresar() {
        val correo = binding.etCorreo.text.toString().trim()
        val clave = binding.etClave.text.toString()

        if (correo.isEmpty() || clave.isEmpty()) {
            mostrarError(getString(R.string.login_error_vacio))
            return
        }

        cargando(true)
        auth.signInWithEmailAndPassword(correo, clave)
            .addOnSuccessListener { irAlMenu() }
            .addOnFailureListener {
                cargando(false)
                mostrarError(getString(R.string.login_error_credenciales))
            }
    }

    private fun mostrarError(mensaje: String) {
        binding.tvError.text = mensaje
        binding.tvError.visibility = View.VISIBLE
    }

    private fun cargando(activo: Boolean) {
        binding.btnIngresar.isEnabled = !activo
        binding.progreso.visibility = if (activo) View.VISIBLE else View.GONE
        if (activo) binding.tvError.visibility = View.GONE
    }

    private fun irAlMenu() {
        startActivity(Intent(this, MenuActivity::class.java))
        finish()
    }
}
