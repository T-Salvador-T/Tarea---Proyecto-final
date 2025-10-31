package edu.udb.sv

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class AddDogActivity : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var dogsRef: DatabaseReference
    private lateinit var etName: TextInputEditText
    private lateinit var etBreed: TextInputEditText
    private lateinit var etAge: TextInputEditText
    private lateinit var etQuantity: TextInputEditText
    private lateinit var etImageUrl: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var btnSave: Button
    private lateinit var progressBar: ProgressBar

    private var isEditing = false
    private var dogId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_dog)

        database = FirebaseDatabase.getInstance()
        dogsRef = database.getReference("dogs")

        initViews()
        checkEditMode()
        setupClickListeners()
    }

    private fun initViews() {
        etName = findViewById(R.id.etName)
        etBreed = findViewById(R.id.etBreed)
        etAge = findViewById(R.id.etAge)
        etQuantity = findViewById(R.id.etQuantity)
        etImageUrl = findViewById(R.id.etImageUrl)
        etDescription = findViewById(R.id.etDescription)
        btnSave = findViewById(R.id.btnSave)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun checkEditMode() {
        dogId = intent.getStringExtra("dog_id")
        if (dogId != null) {
            isEditing = true
            etName.setText(intent.getStringExtra("dog_name"))
            etBreed.setText(intent.getStringExtra("dog_breed"))
            etAge.setText(intent.getStringExtra("dog_age"))
            etQuantity.setText(intent.getStringExtra("dog_quantity"))
            etImageUrl.setText(intent.getStringExtra("dog_image_url"))
            etDescription.setText(intent.getStringExtra("dog_description"))
            btnSave.text = "Actualizar Perro"
        }
    }

    private fun setupClickListeners() {
        btnSave.setOnClickListener {
            saveDog()
        }
    }

    private fun saveDog() {
        val name = etName.text.toString().trim()
        val breed = etBreed.text.toString().trim()
        val age = etAge.text.toString().trim()
        val quantity = etQuantity.text.toString().trim().toIntOrNull() ?: 0
        val imageUrl = etImageUrl.text.toString().trim()
        val description = etDescription.text.toString().trim()

        if (name.isEmpty() || breed.isEmpty() || age.isEmpty() || quantity <= 0) {
            Toast.makeText(this, "Por favor, completa todos los campos requeridos", Toast.LENGTH_SHORT).show()
            return
        }

        showLoading(true)

        val dog = Dog(
            name = name,
            breed = breed,
            age = age,
            quantity = quantity,
            imageUrl = imageUrl,
            description = description
        )

        val databaseOperation = if (isEditing) {
            dogsRef.child(dogId!!).setValue(dog)
        } else {
            dogsRef.push().setValue(dog)
        }

        databaseOperation.addOnCompleteListener { task ->
            showLoading(false)
            if (task.isSuccessful) {
                val message = if (isEditing) "Perro actualizado exitosamente" else "Perro agregado exitosamente"
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Error al guardar perro: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) ProgressBar.VISIBLE else ProgressBar.GONE
        btnSave.isEnabled = !show
    }
}