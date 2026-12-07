package com.example.mirea.adaptadores

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mirea.R
import com.example.mirea.databinding.ItemServicioBinding
import com.example.mirea.model.Servicio
import android.util.Log
/**
 * Adapter de la lista del Directorio de ayuda.
 * Cada tarjeta muestra el servicio y un botón: "Llamar" si tiene teléfono, "Abrir" si tiene página web.
 *
 * @param alLlamar qué hacer al tocar "Llamar" (abrir el marcador con el número).
 * @param alAbrir qué hacer al tocar "Abrir" (abrir la página en el navegador).
 */
class ServiciosAdapter(
    private val alLlamar: (String) -> Unit,
    private val alAbrir: (String) -> Unit
) : RecyclerView.Adapter<ServiciosAdapter.ServicioViewHolder>() {

    private var servicios: List<Servicio> = emptyList()

    /** Reemplaza la lista (por ejemplo, al cambiar de filtro) y redibuja. */
    fun actualizar(nuevos: List<Servicio>) {
        servicios = nuevos
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = servicios.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServicioViewHolder {
        // Log.d("MirEA", "CREAR tarjeta nueva")
        val binding = ItemServicioBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ServicioViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ServicioViewHolder, position: Int) {
        // Log.d("MirEA", "LLENAR tarjeta con el servicio $position")
        holder.mostrar(servicios[position])
    }

    inner class ServicioViewHolder(private val binding: ItemServicioBinding) : RecyclerView.ViewHolder(binding.root) {

        fun mostrar(servicio: Servicio) {
            val contexto = binding.root.context
            binding.tvNombre.text = servicio.nombre
            binding.tvDetalle.text = servicio.detalle

            val telefono = servicio.telefono
            val web = servicio.web
            // Las tarjetas se reutilizan: hay que dejar el botón visible o invisible en todos los casos.
            binding.btnAccion.visibility = if (telefono != null || web != null) View.VISIBLE else View.GONE

            if (telefono != null) {
                binding.btnAccion.setText(R.string.directorio_llamar)
                // TalkBack lee "Llamar a Línea 100" y no solo "Llamar".
                binding.btnAccion.contentDescription = contexto.getString(R.string.directorio_llamar_a, servicio.nombre)
                binding.btnAccion.setOnClickListener { alLlamar(telefono) }
            } else if (web != null) {
                binding.btnAccion.setText(R.string.directorio_abrir)
                binding.btnAccion.contentDescription = contexto.getString(R.string.directorio_abrir_a, servicio.nombre)
                binding.btnAccion.setOnClickListener { alAbrir(web) }
            }
        }
    }
}
