package com.example.mirea.adaptadores

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mirea.R
import com.example.mirea.databinding.ItemPaginaCapacitacionBinding
import com.example.mirea.model.Capacitacion

/**
 * Adapter de las páginas de capacitación.
 * ViewPager2 usa por dentro un RecyclerView, así que su Adapter es igual al de una lista:
 * cada "elemento" es una página completa (un tema).
 */
class CapacitacionesAdapter(private val temas: List<Capacitacion>) :
    RecyclerView.Adapter<CapacitacionesAdapter.PaginaViewHolder>() {

    override fun getItemCount(): Int = temas.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaginaViewHolder {
        val binding = ItemPaginaCapacitacionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PaginaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PaginaViewHolder, position: Int) {
        holder.mostrar(temas[position])
    }

    inner class PaginaViewHolder(private val binding: ItemPaginaCapacitacionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun mostrar(tema: Capacitacion) {
            val contexto = binding.root.context
            binding.tvMinutos.text = contexto.getString(R.string.capacitaciones_minutos, tema.minutos)
            binding.tvTema.text = tema.titulo
            binding.tvContenido.text = tema.puntos.joinToString("\n\n") { "•  $it" }
            // La página reciclada puede venir con scroll de otro tema: se vuelve arriba.
            binding.root.scrollTo(0, 0)
        }
    }
}
