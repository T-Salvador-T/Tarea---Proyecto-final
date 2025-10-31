package edu.udb.sv

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.database.FirebaseDatabase

class CatAdapter(
    private var cats: MutableList<Cat>,
    private val onEditClick: (Cat) -> Unit
) : RecyclerView.Adapter<CatAdapter.CatViewHolder>() {

    private val database = FirebaseDatabase.getInstance()
    private val catsRef = database.getReference("cats")

    class CatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvBreed: TextView = itemView.findViewById(R.id.tvBreed)
        val tvAge: TextView = itemView.findViewById(R.id.tvAge)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val ivCat: ImageView = itemView.findViewById(R.id.ivCat)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cat, parent, false)
        return CatViewHolder(view)
    }

    override fun onBindViewHolder(holder: CatViewHolder, position: Int) {
        val cat = cats[position]

        holder.tvName.text = "Nombre: ${cat.name}"
        holder.tvBreed.text = "Raza: ${cat.breed}"
        holder.tvAge.text = "Edad: ${cat.age}"
        holder.tvQuantity.text = "Disponibles: ${cat.quantity}"

        // Cargar imagen si existe la URL
        if (cat.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(cat.imageUrl)
                .into(holder.ivCat)
            holder.ivCat.visibility = View.VISIBLE
        } else {
            holder.ivCat.visibility = View.GONE
        }

        holder.btnEdit.setOnClickListener {
            onEditClick(cat)
        }

        holder.btnDelete.setOnClickListener {
            deleteCat(cat.id)
        }
    }

    override fun getItemCount(): Int = cats.size

    private fun deleteCat(catId: String?) {
        if (catId != null) {
            catsRef.child(catId).removeValue()
        }
    }

    fun updateList(newCats: MutableList<Cat>) {
        cats = newCats
        notifyDataSetChanged()
    }
}