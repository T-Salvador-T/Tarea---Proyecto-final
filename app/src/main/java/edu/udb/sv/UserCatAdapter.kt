package edu.udb.sv

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class UserCatAdapter(
    private var cats: MutableList<Cat>,
    private val onItemClick: (Cat) -> Unit // ← Agregar este parámetro
) : RecyclerView.Adapter<UserCatAdapter.UserCatViewHolder>() {

    class UserCatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvBreed: TextView = itemView.findViewById(R.id.tvBreed)
        val tvAge: TextView = itemView.findViewById(R.id.tvAge)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val ivCat: ImageView = itemView.findViewById(R.id.ivCat)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserCatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cat_user, parent, false)
        return UserCatViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserCatViewHolder, position: Int) {
        val cat = cats[position]

        holder.tvName.text = cat.name
        holder.tvBreed.text = "Raza: ${cat.breed}"
        holder.tvAge.text = "Edad: ${cat.age}"
        holder.tvQuantity.text = "Disponibles: ${cat.quantity}"
        holder.tvDescription.text = cat.description

        // Cargar imagen si existe la URL
        if (cat.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(cat.imageUrl)
                .into(holder.ivCat)
            holder.ivCat.visibility = View.VISIBLE
        } else {
            holder.ivCat.visibility = View.GONE
        }

        // ← AGREGAR ESTO: Click listener en el item completo
        holder.itemView.setOnClickListener {
            onItemClick(cat)
        }
    }

    override fun getItemCount(): Int = cats.size

    fun updateList(newCats: MutableList<Cat>) {
        cats = newCats
        notifyDataSetChanged()
    }
}