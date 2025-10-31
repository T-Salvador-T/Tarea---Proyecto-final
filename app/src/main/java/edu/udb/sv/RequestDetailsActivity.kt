package edu.udb.sv

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.*

class RequestDetailActivity : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var auth: FirebaseAuth
    private lateinit var arrowBack: ImageView
    private lateinit var tvPetName: TextView
    private lateinit var tvPetType: TextView
    private lateinit var tvUserName: TextView
    private lateinit var tvUserEmail: TextView
    private lateinit var tvUserPhone: TextView
    private lateinit var tvUserAddress: TextView
    private lateinit var tvReason: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvDate: TextView
    private lateinit var btnApprove: Button
    private lateinit var btnReject: Button

    private var requestId: String = ""
    private lateinit var currentRequest: Request

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_request_details)

        database = FirebaseDatabase.getInstance()
        auth = FirebaseAuth.getInstance()

        initViews()
        getIntentData()
        loadRequestDetails()
        setupClickListeners()
    }

    private fun initViews() {
        arrowBack = findViewById(R.id.arrowBack)
        tvPetName = findViewById(R.id.tvPetName)
        tvPetType = findViewById(R.id.tvPetType)
        tvUserName = findViewById(R.id.tvUserName)
        tvUserEmail = findViewById(R.id.tvUserEmail)
        tvUserPhone = findViewById(R.id.tvUserPhone)
        tvUserAddress = findViewById(R.id.tvUserAddress)
        tvReason = findViewById(R.id.tvReason)
        tvStatus = findViewById(R.id.tvStatus)
        tvDate = findViewById(R.id.tvDate)
        btnApprove = findViewById(R.id.btnApprove)
        btnReject = findViewById(R.id.btnReject)
    }

    private fun getIntentData() {
        requestId = intent.getStringExtra("REQUEST_ID") ?: ""
        if (requestId.isEmpty()) {
            Toast.makeText(this, "Error: No se seleccionó solicitud", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun loadRequestDetails() {
        database.getReference("adoption_requests").child(requestId)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val request = snapshot.getValue(Request::class.java)
                    request?.let {
                        // ← CORRECCIÓN: Usar variable local y asignar ID
                        it.id = snapshot.key ?: ""
                        currentRequest = it
                        displayRequestData()
                    } ?: run {
                        Toast.makeText(this, "Error al parsear solicitud", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                } else {
                    Toast.makeText(this, "Solicitud no encontrada", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al cargar solicitud", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun displayRequestData() {
        tvPetName.text = "Mascota: ${currentRequest.petName}"
        tvPetType.text = "Tipo: ${if (currentRequest.petType == "dog") "Perro" else "Gato"}"
        tvUserName.text = "Nombre: ${currentRequest.userName}"
        tvUserEmail.text = "Email: ${currentRequest.userEmail}"
        tvUserPhone.text = "Teléfono: ${currentRequest.userPhone}"
        tvUserAddress.text = "Dirección: ${currentRequest.userAddress}"
        tvReason.text = "Motivo: ${currentRequest.reason}"

        // Mostrar estado con color
        val statusText = when (currentRequest.status) {
            "pending" -> "PENDIENTE ⏳"
            "approved" -> "APROBADA ✅"
            "rejected" -> "RECHAZADA ❌"
            else -> currentRequest.status.uppercase()
        }
        tvStatus.text = "Estado: $statusText"

        val date = Date(currentRequest.createdAt)
        val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        tvDate.text = "Solicitado: ${formatter.format(date)}"

        // ← PARTE IMPORTANTE: Mostrar botones solo si es EMPLEADO y está PENDIENTE
        val isEmployee = intent.getBooleanExtra("IS_EMPLOYEE", false)

        if (currentRequest.status == "pending" && isEmployee) {
            btnApprove.visibility = View.VISIBLE
            btnReject.visibility = View.VISIBLE
            // Mostrar mensaje para empleado
            Toast.makeText(this, "Puedes aprobar o rechazar esta solicitud", Toast.LENGTH_SHORT).show()
        } else {
            btnApprove.visibility = View.GONE
            btnReject.visibility = View.GONE
            if (currentRequest.status != "pending") {
                Toast.makeText(this, "Esta solicitud ya fue procesada", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupClickListeners() {
        arrowBack.setOnClickListener {
            finish()
        }

        btnApprove.setOnClickListener {
            updateRequestStatus("approved")
        }

        btnReject.setOnClickListener {
            updateRequestStatus("rejected")
        }
    }

    private fun updateRequestStatus(newStatus: String) {
        val updates = HashMap<String, Any>()
        updates["status"] = newStatus
        updates["processedAt"] = Date().time
        updates["processedBy"] = auth.currentUser?.uid ?: ""

        database.getReference("adoption_requests").child(requestId)
            .updateChildren(updates)
            .addOnSuccessListener {
                if (newStatus == "approved") {
                    // Reducir cantidad de la mascota
                    reducePetQuantity()
                    // Notificar al usuario
                    notifyUser("aprobada")
                } else {
                    notifyUser("rechazada")
                }

                Toast.makeText(this, "Solicitud $newStatus", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al actualizar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun reducePetQuantity() {
        val collection = if (currentRequest.petType == "dog") "dogs" else "cats"

        database.getReference(collection).child(currentRequest.petId)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val currentQuantity = snapshot.child("quantity").getValue(Int::class.java) ?: 0
                    val newQuantity = currentQuantity - 1

                    if (newQuantity >= 0) {
                        database.getReference(collection).child(currentRequest.petId)
                            .child("quantity").setValue(newQuantity)
                    }
                }
            }
    }

    private fun notifyUser(status: String) {
        // Crear notificación en la base de datos para el usuario
        val notification = HashMap<String, Any>()
        notification["userId"] = currentRequest.userId
        notification["title"] = "Solicitud de adopción $status"
        notification["message"] = "Tu solicitud para adoptar a ${currentRequest.petName} ha sido $status"
        notification["timestamp"] = Date().time
        notification["read"] = false

        database.getReference("notifications").push().setValue(notification)
    }
}