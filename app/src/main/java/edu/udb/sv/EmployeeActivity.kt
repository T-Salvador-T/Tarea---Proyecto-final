package edu.udb.sv

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import com.google.firebase.auth.FirebaseAuth

class EmployeeActivity : AppCompatActivity() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_employee)

        initViews()
    }

    private fun initViews() {
        val btnAddUser: Button = findViewById(R.id.btnAddUser)
        val btnDogs: Button = findViewById(R.id.btnDogs)
        val btnCats: Button = findViewById(R.id.btnCats)
        val btnLogout: Button = findViewById(R.id.btnLogout)
        val btnRequests: Button = findViewById(R.id.btnRequests) // ← AGREGAR ESTE

        btnAddUser.setOnClickListener {
            val intent = Intent(this, NewEmploye::class.java)
            startActivity(intent)
        }

        btnDogs.setOnClickListener {
            val intent = Intent(this, ManageDogsActivity::class.java)
            startActivity(intent)
        }

        btnCats.setOnClickListener {
            val intent = Intent(this, ManageCatsActivity::class.java)
            startActivity(intent)
        }

        // ← AGREGAR ESTE NUEVO LISTENER
        btnRequests.setOnClickListener {
            val intent = Intent(this, RequestListActivity::class.java)
            startActivity(intent)
        }

        btnLogout.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}