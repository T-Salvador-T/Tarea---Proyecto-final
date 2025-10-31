package edu.udb.sv

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class ManageDogsActivity : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var dogsRef: DatabaseReference
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAddDog: Button
    private lateinit var dogsList: MutableList<Dog>
    private lateinit var adapter: DogAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_dogs)

        database = FirebaseDatabase.getInstance()
        dogsRef = database.getReference("dogs")

        initViews()
        setupRecyclerView()
        loadDogs()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewDogs)
        btnAddDog = findViewById(R.id.btnAddDog)

        btnAddDog.setOnClickListener {
            val intent = Intent(this, AddDogActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        dogsList = mutableListOf()
        adapter = DogAdapter(dogsList) { dog ->
            // Editar perro
            val intent = Intent(this, AddDogActivity::class.java)
            intent.putExtra("dog_id", dog.id)
            intent.putExtra("dog_name", dog.name)
            intent.putExtra("dog_breed", dog.breed)
            intent.putExtra("dog_age", dog.age)
            intent.putExtra("dog_quantity", dog.quantity.toString())
            intent.putExtra("dog_image_url", dog.imageUrl)
            intent.putExtra("dog_description", dog.description)
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun loadDogs() {
        dogsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                dogsList.clear()
                for (dogSnapshot in snapshot.children) {
                    val dog = dogSnapshot.getValue(Dog::class.java)
                    dog?.id = dogSnapshot.key
                    dog?.let { dogsList.add(it) }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                // Manejar error
            }
        })
    }
}

data class Dog(
    var id: String? = null,
    val name: String = "",
    val breed: String = "",
    val age: String = "",
    val quantity: Int = 0,
    val description: String = "",
    val imageUrl: String = ""
)