package edu.udb.sv

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class ManageCatsActivity : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var catsRef: DatabaseReference
    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAddCat: Button
    private lateinit var catsList: MutableList<Cat>
    private lateinit var adapter: CatAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_cats)

        database = FirebaseDatabase.getInstance()
        catsRef = database.getReference("cats")

        initViews()
        setupRecyclerView()
        loadCats()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewCats)
        btnAddCat = findViewById(R.id.btnAddCat)

        btnAddCat.setOnClickListener {
            val intent = Intent(this, AddCatActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        catsList = mutableListOf()
        adapter = CatAdapter(catsList) { cat ->
            // Editar gato
            val intent = Intent(this, AddCatActivity::class.java)
            intent.putExtra("cat_id", cat.id)
            intent.putExtra("cat_name", cat.name)
            intent.putExtra("cat_breed", cat.breed)
            intent.putExtra("cat_age", cat.age)
            intent.putExtra("cat_quantity", cat.quantity.toString())
            intent.putExtra("cat_image_url", cat.imageUrl)
            intent.putExtra("cat_description", cat.description)
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun loadCats() {
        catsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                catsList.clear()
                for (catSnapshot in snapshot.children) {
                    val cat = catSnapshot.getValue(Cat::class.java)
                    cat?.id = catSnapshot.key
                    cat?.let { catsList.add(it) }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                // Manejar error
            }
        })
    }
}

data class Cat(
    var id: String? = null,
    val name: String = "",
    val breed: String = "",
    val age: String = "",
    val quantity: Int = 0,
    val description: String = "",
    val imageUrl: String = ""
)