package com.example.mirea.adaptadores

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.mirea.R
import com.example.mirea.colorDeNivel
import com.example.mirea.databinding.ItemCasoBinding
import com.example.mirea.datos.Formato
import com.example.mirea.model.Caso
import com.example.mirea.nombreDeNivel

/**
 * Adapter de la lista de "Mis casos".
 * El RecyclerView le pide al Adapter cuántos elementos hay (getItemCount), que cree una tarjeta
 * (onCreateViewHolder) y que la llene con los datos de un caso (onBindViewHolder).
 * Las tarjetas que salen de la pantalla se reutilizan para los casos que entran.
 *
 * @param alTocar qué hacer cuando el docente toca un caso (abrir su detalle).
 */
class CasosAdapter(private val alTocar: (Caso) -> Unit) : RecyclerView.Adapter<CasosAdapter.CasoViewHolder>() {

    private var casos: List<Caso> = emptyList()

    /** Reemplaza la lista y redibuja. */
    fun actualizar(nuevos: List<Caso>) {
        casos = nuevos
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = casos.size

    /** Crea una tarjeta vacía a partir de item_caso.xml. */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CasoViewHolder {
        val binding = ItemCasoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CasoViewHolder(binding)
    }

    /** Llena la tarjeta de la posición indicada con los datos de su caso. */
    override fun onBindViewHolder(holder: CasoViewHolder, position: Int) {
        holder.mostrar(casos[position])
    }

    /** Guarda las vistas de una tarjeta para no buscarlas cada vez. */
    inner class CasoViewHolder(private val binding: ItemCasoBinding) : RecyclerView.ViewHolder(binding.root) {

        fun mostrar(caso: Caso) {
            val contexto = binding.root.context
            val nivel = caso.resultado.nivel

            binding.tvCodigo.text = caso.titulo
            // Etiqueta del nivel: color + texto, nunca solo color.
            binding.tvEtiqueta.text = nombreDeNivel(nivel)
            binding.tvEtiqueta.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(contexto, colorDeNivel(nivel)))
            binding.tvResumen.text = resumen(caso)

            binding.root.setOnClickListener { alTocar(caso) }
        }

        /**
         * Ejemplos:
         * "Violencia en casa · 12 nov · 1 de 3 pasos cumplidos"
         * "1 señal · 3 dic · Reevaluar el 17 dic · Antes: Ámbar"
         */
        private fun resumen(caso: Caso): String {
            val contexto = binding.root.context
            val partes = mutableListOf(caso.motivo, Formato.fecha(caso.fecha))

            val reevaluar = caso.fechaReevaluar
            if (reevaluar != null) {
                partes += contexto.getString(R.string.casos_reevaluar_el, Formato.fecha(reevaluar))
            } else {
                partes += contexto.getString(R.string.casos_pasos, caso.pasosCumplidos, caso.totalPasos)
            }

            // Si se reevaluó, muestra el nivel anterior para ver el cambio.
            val anterior = caso.historial.lastOrNull()
            if (anterior != null) {
                partes += contexto.getString(R.string.casos_antes, nombreDeNivel(anterior.nivel))
            }
            return partes.joinToString(" · ")
        }
    }
}
