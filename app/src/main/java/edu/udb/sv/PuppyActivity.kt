package edu.udb.sv

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class PuppyActivity : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var dogsRef: DatabaseReference
    private lateinit var recyclerView: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var arrowBack: ImageView
    private lateinit var adapter: UserDogAdapter
    private lateinit var allDogs: MutableList<Dog>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_puppy)

        database = FirebaseDatabase.getInstance()
        dogsRef = database.getReference("dogs")

        initViews()
        setupRecyclerView()
        loadDogs()
        setupSearch()
        setupClickListeners()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerPuppy)
        etSearch = findViewById(R.id.etSearch)
        arrowBack = findViewById(R.id.arrowBack)
    }

    private fun setupRecyclerView() {
        allDogs = mutableListOf()
        adapter = UserDogAdapter(allDogs) { dog ->
            // ← Esto se ejecutará cuando se haga click en un perro
            val intent = Intent(this@PuppyActivity, RequestActivity::class.java).apply {
                putExtra("PET_ID", dog.id ?: "")
                putExtra("PET_NAME", dog.name)
                putExtra("PET_TYPE", "dog")
            }
            startActivity(intent)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun loadDogs() {
        dogsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                allDogs.clear()
                for (dogSnapshot in snapshot.children) {
                    val dog = dogSnapshot.getValue(Dog::class.java)
                    dog?.id = dogSnapshot.key
                    dog?.let {
                        if (it.quantity > 0) { // Solo mostrar perros disponibles
                            allDogs.add(it)
                        }
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@PuppyActivity, "Error al cargar perros", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupSearch() {
        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else {
                false
            }
        }
    }

    private fun setupClickListeners() {
        arrowBack.setOnClickListener {
            finish()
        }
    }

    private fun performSearch() {
        val searchText = etSearch.text.toString().trim().lowercase()
        if (searchText.isEmpty()) {
            adapter.updateList(allDogs)
            return
        }

        val filteredDogs = allDogs.filter { dog ->
            dog.name.lowercase().contains(searchText) ||
                    dog.breed.lowercase().contains(searchText) ||
                    dog.description.lowercase().contains(searchText)
        }.toMutableList()

        adapter.updateList(filteredDogs)

        if (filteredDogs.isEmpty()) {
            Toast.makeText(this, "No se encontraron perros", Toast.LENGTH_SHORT).show()
        }
    }
}