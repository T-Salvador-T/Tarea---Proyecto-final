package edu.udb.sv

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class RequestListActivity : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var requestsRef: DatabaseReference
    private lateinit var recyclerView: RecyclerView
    private lateinit var arrowBack: ImageView
    private lateinit var adapter: RequestAdapter
    private lateinit var allRequests: MutableList<Request>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_request_list)

        database = FirebaseDatabase.getInstance()
        requestsRef = database.getReference("adoption_requests")

        initViews()
        setupRecyclerView()
        loadRequests()
        setupClickListeners()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewRequests)
        arrowBack = findViewById(R.id.arrowBack)
    }

    private fun setupRecyclerView() {
        allRequests = mutableListOf()

        adapter = RequestAdapter(allRequests,
            onItemClick = { request ->
                // Click en el item - ver detalles
                Toast.makeText(this, "Click en: ${request.petName}", Toast.LENGTH_SHORT).show()

                val intent = Intent(this@RequestListActivity, RequestDetailActivity::class.java).apply {
                    putExtra("REQUEST_ID", request.id)
                    putExtra("IS_EMPLOYEE", true)
                }
                startActivity(intent)
            },
            onDeleteClick = { request ->
                // Click en eliminar
                showDeleteConfirmation(request)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun loadRequests() {
        requestsRef.orderByChild("createdAt").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                allRequests.clear()
                for (requestSnapshot in snapshot.children) {
                    val request = requestSnapshot.getValue(Request::class.java)
                    request?.let {
                        it.id = requestSnapshot.key ?: ""
                        allRequests.add(it)
                    }
                }
                adapter.notifyDataSetChanged()

                // Mostrar conteo de solicitudes
                val pendingCount = allRequests.count { it.status == "pending" }
                Toast.makeText(this@RequestListActivity,
                    "Solicitudes: ${allRequests.size} (Pendientes: $pendingCount)",
                    Toast.LENGTH_SHORT).show()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@RequestListActivity, "Error al cargar solicitudes", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupClickListeners() {
        arrowBack.setOnClickListener {
            finish()
        }
    }

    private fun showDeleteConfirmation(request: Request) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Eliminar Solicitud")
            .setMessage("¿Estás seguro de eliminar la solicitud para ${request.petName} de ${request.userName}?")
            .setPositiveButton("Eliminar") { _, _ ->
                deleteRequest(request)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun deleteRequest(request: Request) {
        database.getReference("adoption_requests").child(request.id)
            .removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, " Solicitud eliminada", Toast.LENGTH_SHORT).show()
                // No necesitas llamar notifyDataSetChanged() porque el ValueEventListener se actualiza automáticamente
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, " Error al eliminar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}