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

class DogAdapter(
    private var dogs: MutableList<Dog>,
    private val onEditClick: (Dog) -> Unit
) : RecyclerView.Adapter<DogAdapter.DogViewHolder>() {

    private val database = FirebaseDatabase.getInstance()
    private val dogsRef = database.getReference("dogs")

    class DogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvBreed: TextView = itemView.findViewById(R.id.tvBreed)
        val tvAge: TextView = itemView.findViewById(R.id.tvAge)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val ivDog: ImageView = itemView.findViewById(R.id.ivDog)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DogViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dog, parent, false)
        return DogViewHolder(view)
    }

    override fun onBindViewHolder(holder: DogViewHolder, position: Int) {
        val dog = dogs[position]

        holder.tvName.text = "Nombre: ${dog.name}"
        holder.tvBreed.text = "Raza: ${dog.breed}"
        holder.tvAge.text = "Edad: ${dog.age}"
        holder.tvQuantity.text = "Disponibles: ${dog.quantity}"

        // Cargar imagen si existe la URL
        if (dog.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(dog.imageUrl)
                .into(holder.ivDog)
            holder.ivDog.visibility = View.VISIBLE
        } else {
            holder.ivDog.visibility = View.GONE
        }

        holder.btnEdit.setOnClickListener {
            onEditClick(dog)
        }

        holder.btnDelete.setOnClickListener {
            deleteDog(dog.id)
        }
    }

    override fun getItemCount(): Int = dogs.size

    private fun deleteDog(dogId: String?) {
        if (dogId != null) {
            dogsRef.child(dogId).removeValue()
        }
    }

    fun updateList(newDogs: MutableList<Dog>) {
        dogs = newDogs
        notifyDataSetChanged()
    }
}