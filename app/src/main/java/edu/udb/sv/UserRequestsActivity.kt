package edu.udb.sv

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class UserRequestsActivity : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var requestsRef: DatabaseReference
    private lateinit var recyclerView: RecyclerView
    private lateinit var arrowBack: ImageView
    private lateinit var adapter: RequestAdapter
    private lateinit var allRequests: MutableList<Request>
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_requests)

        database = FirebaseDatabase.getInstance()
        requestsRef = database.getReference("adoption_requests")
        auth = FirebaseAuth.getInstance()

        initViews()
        setupRecyclerView()
        loadUserRequests()
        setupClickListeners()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewUserRequests)
        arrowBack = findViewById(R.id.arrowBack)
    }

    private fun setupRecyclerView() {
        allRequests = mutableListOf()

        adapter = RequestAdapter(allRequests,
            onItemClick = { request ->
                // Click en el item - ver detalles (solo lectura para usuarios)
                val intent = Intent(this@UserRequestsActivity, RequestDetailActivity::class.java).apply {
                    putExtra("REQUEST_ID", request.id)
                    putExtra("IS_EMPLOYEE", false) // Usuario normal, sin botones
                }
                startActivity(intent)
            },
            onDeleteClick = { request ->
                // ← CORREGIDO: Ahora SÍ pueden eliminar
                showDeleteConfirmation(request)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun loadUserRequests() {
        val currentUserId = auth.currentUser?.uid ?: ""

        if (currentUserId.isEmpty()) {
            Toast.makeText(this, "Error: Usuario no identificado", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        requestsRef.orderByChild("userId").equalTo(currentUserId)
            .addValueEventListener(object : ValueEventListener {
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

                    if (allRequests.isEmpty()) {
                        Toast.makeText(this@UserRequestsActivity, "No tienes solicitudes", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@UserRequestsActivity, "Error al cargar solicitudes", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun setupClickListeners() {
        arrowBack.setOnClickListener {
            finish()
        }
    }

    // ← AGREGAR ESTOS MÉTODOS NUEVOS
    private fun showDeleteConfirmation(request: Request) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Eliminar Solicitud")
            .setMessage("¿Estás seguro de eliminar TU solicitud para ${request.petName}?")
            .setPositiveButton("Eliminar") { _, _ ->
                deleteRequest(request)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun deleteRequest(request: Request) {
        // Verificar que el usuario solo puede eliminar SUS propias solicitudes
        val currentUserId = auth.currentUser?.uid ?: ""
        if (request.userId != currentUserId) {
            Toast.makeText(this, "No puedes eliminar esta solicitud", Toast.LENGTH_SHORT).show()
            return
        }

        // Solo permitir eliminar solicitudes pendientes
        if (request.status != "pending") {
            Toast.makeText(this, "Solo puedes eliminar solicitudes pendientes", Toast.LENGTH_SHORT).show()
            return
        }

        database.getReference("adoption_requests").child(request.id)
            .removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, " Solicitud eliminada", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, " Error al eliminar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}