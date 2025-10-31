package edu.udb.sv

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase

class NewEmploye : AppCompatActivity() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()

    private lateinit var etName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var radioGroupRole: RadioGroup
    private lateinit var radioUser: RadioButton
    private lateinit var radioEmployee: RadioButton
    private lateinit var btnAddUser: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var arrowBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_employe)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        radioGroupRole = findViewById(R.id.radioGroupRole)
        radioUser = findViewById(R.id.radioUser)
        radioEmployee = findViewById(R.id.radioEmployee)
        btnAddUser = findViewById(R.id.btnAddUser)
        progressBar = findViewById(R.id.progressBar)
        arrowBack = findViewById(R.id.arrowBack)
    }

    private fun setupClickListeners() {
        btnAddUser.setOnClickListener {
            addUser()
        }

        arrowBack.setOnClickListener {
            finish()
        }
    }

    private fun addUser() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val selectedRole = when (radioGroupRole.checkedRadioButtonId) {
            R.id.radioEmployee -> "employee"
            else -> "user"
        }

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        showLoading(true)

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        val profileUpdates = UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build()

                        user.updateProfile(profileUpdates)
                            .addOnCompleteListener { profileTask ->
                                if (profileTask.isSuccessful) {
                                    saveUserToDatabase(user.uid, name, email, selectedRole)
                                } else {
                                    showLoading(false)
                                    Toast.makeText(this, "Error al actualizar perfil", Toast.LENGTH_SHORT).show()
                                }
                            }
                    } else {
                        showLoading(false)
                        Toast.makeText(this, "Error: usuario no creado", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    showLoading(false)
                    Toast.makeText(this, "Error al crear usuario: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun saveUserToDatabase(userId: String, name: String, email: String, role: String) {
        val user = hashMapOf(
            "name" to name,
            "email" to email,
            "role" to role, // Puede ser "user" o "employee"
            "createdAt" to System.currentTimeMillis()
        )

        database.getReference("users").child(userId).setValue(user)
            .addOnCompleteListener { task ->
                showLoading(false)
                if (task.isSuccessful) {
                    Toast.makeText(this, "Usuario agregado exitosamente", Toast.LENGTH_SHORT).show()
                    clearForm()
                } else {
                    Toast.makeText(this, "Error al guardar datos del usuario", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun clearForm() {
        etName.text?.clear()
        etEmail.text?.clear()
        etPassword.text?.clear()
        radioUser.isChecked = true // Volver a usuario por defecto
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) ProgressBar.VISIBLE else ProgressBar.GONE
        btnAddUser.isEnabled = !show
    }
}