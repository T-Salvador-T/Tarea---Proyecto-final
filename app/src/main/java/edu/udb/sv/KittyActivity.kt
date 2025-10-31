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

class KittyActivity : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var catsRef: DatabaseReference
    private lateinit var recyclerView: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var arrowBack: ImageView
    private lateinit var adapter: UserCatAdapter
    private lateinit var allCats: MutableList<Cat>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kitty)

        database = FirebaseDatabase.getInstance()
        catsRef = database.getReference("cats")

        initViews()
        setupRecyclerView()
        loadCats()
        setupSearch()
        setupClickListeners()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerKitty)
        etSearch = findViewById(R.id.etSearch)
        arrowBack = findViewById(R.id.arrowBack)
    }

    private fun setupRecyclerView() {
        allCats = mutableListOf()

        // ← SOLO UNA VEZ creas el adaptador con el click listener
        adapter = UserCatAdapter(allCats) { cat ->
            val intent = Intent(this@KittyActivity, RequestActivity::class.java).apply {
                putExtra("PET_ID", cat.id ?: "")
                putExtra("PET_NAME", cat.name)
                putExtra("PET_TYPE", "cat")
            }
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun loadCats() {
        catsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                allCats.clear()
                for (catSnapshot in snapshot.children) {
                    val cat = catSnapshot.getValue(Cat::class.java)
                    cat?.id = catSnapshot.key
                    cat?.let {
                        if (it.quantity > 0) { // Solo mostrar gatos disponibles
                            allCats.add(it)
                        }
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@KittyActivity, "Error al cargar gatos", Toast.LENGTH_SHORT).show()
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
            adapter.updateList(allCats)
            return
        }

        val filteredCats = allCats.filter { cat ->
            cat.name.lowercase().contains(searchText) ||
                    cat.breed.lowercase().contains(searchText) ||
                    cat.description.lowercase().contains(searchText)
        }.toMutableList()

        adapter.updateList(filteredCats)

        if (filteredCats.isEmpty()) {
            Toast.makeText(this, "No se encontraron gatos", Toast.LENGTH_SHORT).show()
        }
    }
}