package edu.udb.sv

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class RequestActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etAddress: EditText
    private lateinit var etReason: EditText
    private lateinit var btnSendRequest: Button
    private lateinit var arrowBack: ImageView

    private var selectedPetId: String = ""
    private var selectedPetName: String = ""
    private var selectedPetType: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            setContentView(R.layout.activity_request)
            initFirebase()
            initViews()
            setupClickListeners()
            getIntentData()
            loadUserData()
        } catch (e: Exception) {
            Toast.makeText(this, "Error al iniciar actividad: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
            finish()
        }
    }

    private fun initFirebase() {
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference
    }

    private fun initViews() {
        try {
            etName = findViewById(R.id.etName)
            etEmail = findViewById(R.id.etEmail)
            etPhone = findViewById(R.id.etPhone)
            etAddress = findViewById(R.id.etAddress)
            etReason = findViewById(R.id.etReason)
            btnSendRequest = findViewById(R.id.btnSendRequest)
            arrowBack = findViewById(R.id.arrowBack)
        } catch (e: Exception) {
            Toast.makeText(this, "Error: No se encontraron algunas vistas", Toast.LENGTH_LONG).show()
            throw e // Relanzar para ver el error completo
        }
    }

    private fun setupClickListeners() {
        arrowBack.setOnClickListener {
            finish()
        }

        btnSendRequest.setOnClickListener {
            sendAdoptionRequest()
        }
    }

    private fun getIntentData() {
        try {
            selectedPetId = intent.getStringExtra("PET_ID") ?: ""
            selectedPetName = intent.getStringExtra("PET_NAME") ?: ""
            selectedPetType = intent.getStringExtra("PET_TYPE") ?: ""

            if (selectedPetId.isEmpty()) {
                Toast.makeText(this, "Error: No se seleccionó mascota", Toast.LENGTH_SHORT).show()
                finish()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error obteniendo datos: ${e.message}", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun loadUserData() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            // Cargar datos del usuario desde Realtime Database
            database.child("users").child(currentUser.uid)
                .get()
                .addOnSuccessListener { dataSnapshot ->
                    try {
                        if (dataSnapshot.exists()) {
                            etName.setText(dataSnapshot.child("name").getValue(String::class.java) ?: "")
                            etEmail.setText(dataSnapshot.child("email").getValue(String::class.java) ?: currentUser.email ?: "")
                            etPhone.setText(dataSnapshot.child("phone").getValue(String::class.java) ?: "")
                            etAddress.setText(dataSnapshot.child("address").getValue(String::class.java) ?: "")
                        } else {
                            // Si no existe en users, usar datos básicos de auth
                            etEmail.setText(currentUser.email ?: "")
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this, "Error cargando datos usuario", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener {
                    etEmail.setText(currentUser.email ?: "")
                }
        }
    }

    private fun sendAdoptionRequest() {
        if (!validateFields()) return

        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "Debe iniciar sesión para enviar solicitud", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val requestId = database.child("adoption_requests").push().key ?: ""

            val request = Request(
                id = requestId,
                userId = currentUser.uid,
                petId = selectedPetId,
                petName = selectedPetName,
                petType = selectedPetType,
                userName = etName.text.toString().trim(),
                userEmail = etEmail.text.toString().trim(),
                userPhone = etPhone.text.toString().trim(),
                userAddress = etAddress.text.toString().trim(),
                reason = etReason.text.toString().trim()
            )

            // Guardar solicitud en Realtime Database
            database.child("adoption_requests").child(requestId)
                .setValue(request)
                .addOnSuccessListener {
                    Toast.makeText(this, "Solicitud enviada exitosamente", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error al enviar solicitud: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        } catch (e: Exception) {
            Toast.makeText(this, "Error creando solicitud: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun validateFields(): Boolean {
        return try {
            if (etName.text.toString().trim().isEmpty()) {
                etName.error = "Nombre requerido"
                return false
            }
            if (etEmail.text.toString().trim().isEmpty()) {
                etEmail.error = "Email requerido"
                return false
            }
            if (etPhone.text.toString().trim().isEmpty()) {
                etPhone.error = "Teléfono requerido"
                return false
            }
            if (etAddress.text.toString().trim().isEmpty()) {
                etAddress.error = "Dirección requerida"
                return false
            }
            if (etReason.text.toString().trim().isEmpty()) {
                etReason.error = "Motivo requerido"
                return false
            }
            true
        } catch (e: Exception) {
            Toast.makeText(this, "Error validando campos", Toast.LENGTH_SHORT).show()
            false
        }
    }
}