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
        btnMyRequest = findViewById(R.id.btnMyRequest)
        btnAdoptPuppy = findViewById(R.id.btnAdoptPuppy)
        btnAdoptKitty = findViewById(R.id.btnAdoptKitty)
        btnLogout = findViewById(R.id.btnLogout)

        // ← QUITADO: etBuscar ya no existe en el layout
    }

    private fun setupClickListeners() {
        btnMyRequest.setOnClickListener {
            val intent = Intent(this, UserRequestsActivity::class.java)
            startActivity(intent)
        }

        btnAdoptPuppy.setOnClickListener {
            val intent = Intent(this, PuppyActivity::class.java)
            startActivity(intent)
        }

        btnAdoptKitty.setOnClickListener {
            val intent = Intent(this, KittyActivity::class.java)
            startActivity(intent)
        }

        btnLogout.setOnClickListener {
            logout()
        }

        // ← QUITADO: El listener de búsqueda ya no es necesario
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