package edu.udb.sv

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class UserDogAdapter(
    private var dogs: MutableList<Dog>,
    private val onItemClick: (Dog) -> Unit // ← Agregar este parámetro
) : RecyclerView.Adapter<UserDogAdapter.UserDogViewHolder>() {

    class UserDogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvBreed: TextView = itemView.findViewById(R.id.tvBreed)
        val tvAge: TextView = itemView.findViewById(R.id.tvAge)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val ivDog: ImageView = itemView.findViewById(R.id.ivDog)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserDogViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dog_user, parent, false)
        return UserDogViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserDogViewHolder, position: Int) {
        val dog = dogs[position]

        holder.tvName.text = dog.name
        holder.tvBreed.text = "Raza: ${dog.breed}"
        holder.tvAge.text = "Edad: ${dog.age}"
        holder.tvQuantity.text = "Disponibles: ${dog.quantity}"
        holder.tvDescription.text = dog.description

        // Cargar imagen si existe la URL
        if (dog.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(dog.imageUrl)
                .into(holder.ivDog)
            holder.ivDog.visibility = View.VISIBLE
        } else {
            holder.ivDog.visibility = View.GONE
        }

        // ← AGREGAR ESTO: Click listener en el item completo
        holder.itemView.setOnClickListener {
            onItemClick(dog)
        }
    }

    override fun getItemCount(): Int = dogs.size

    fun updateList(newDogs: MutableList<Dog>) {
        dogs = newDogs
        notifyDataSetChanged()
    }
}