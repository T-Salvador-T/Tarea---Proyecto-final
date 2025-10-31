package edu.udb.sv

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class UserActivity : AppCompatActivity() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()

    private lateinit var tvUserName: TextView
    private lateinit var etBuscar: TextInputEditText
    private lateinit var btnMyRequest: android.widget.LinearLayout
    private lateinit var btnAdoptPuppy: android.widget.LinearLayout
    private lateinit var btnAdoptKitty: android.widget.LinearLayout
    private lateinit var btnLogout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user)

        initViews()
        setupClickListeners()
        loadUserData()
    }

    private fun initViews() {
        tvUserName = findViewById(R.id.tvUserName)
        etBuscar = findViewById(R.id.etBuscar)
        btnMyRequest = findViewById(R.id.btnMyRequest)
        btnAdoptPuppy = findViewById(R.id.btnAdoptPuppy)
        btnAdoptKitty = findViewById(R.id.btnAdoptKitty)
        btnLogout = findViewById(R.id.btnLogout)
    }

    private fun setupClickListeners() {
        btnMyRequest.setOnClickListener {
            // ← CORREGIDO: Ir a MIS SOLICITUDES (no al formulario)
            val intent = Intent(this, UserRequestsActivity::class.java)
            startActivity(intent)
        }

        btnAdoptPuppy.setOnClickListener {
            // Ir a Lista de Perros para Adopción
            val intent = Intent(this, PuppyActivity::class.java)
            startActivity(intent)
        }

        btnAdoptKitty.setOnClickListener {
            // Ir a Lista de Gatos para Adopción
            val intent = Intent(this, KittyActivity::class.java)
            startActivity(intent)
        }

        btnLogout.setOnClickListener {
            logout()
        }

        // Buscar (funcionalidad básica)
        etBuscar.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else {
                false
            }
        }
    }

    private fun loadUserData() {
        val currentUser = auth.currentUser
        currentUser?.let { user ->
            // Mostrar email temporalmente
            tvUserName.text = user.email

            // Cargar datos del usuario desde Firebase
            val userRef = database.getReference("users").child(user.uid)
            userRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val userName = snapshot.child("name").getValue(String::class.java)
                        userName?.let {
                            tvUserName.text = it
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Manejar error
                }
            })
        }
    }

    private fun performSearch() {
        val searchText = etBuscar.text.toString().trim()
        if (searchText.isNotEmpty()) {
            Toast.makeText(this, "Buscando: $searchText", Toast.LENGTH_SHORT).show()
            // Aquí puedes implementar la búsqueda en Firebase
        }
    }

    private fun logout() {
        auth.signOut()
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onBackPressed() {
        // Prevenir que el usuario regrese al login con back button
        moveTaskToBack(true)
    }
}