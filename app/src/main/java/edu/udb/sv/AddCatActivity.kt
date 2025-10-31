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

class AddCatActivity : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var catsRef: DatabaseReference
    private lateinit var etName: TextInputEditText
    private lateinit var etBreed: TextInputEditText
    private lateinit var etAge: TextInputEditText
    private lateinit var etQuantity: TextInputEditText
    private lateinit var etImageUrl: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var btnSave: Button
    private lateinit var progressBar: ProgressBar

    private var isEditing = false
    private var catId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_cat)

        database = FirebaseDatabase.getInstance()
        catsRef = database.getReference("cats")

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
        catId = intent.getStringExtra("cat_id")
        if (catId != null) {
            isEditing = true
            etName.setText(intent.getStringExtra("cat_name"))
            etBreed.setText(intent.getStringExtra("cat_breed"))
            etAge.setText(intent.getStringExtra("cat_age"))
            etQuantity.setText(intent.getStringExtra("cat_quantity"))
            etImageUrl.setText(intent.getStringExtra("cat_image_url"))
            etDescription.setText(intent.getStringExtra("cat_description"))
            btnSave.text = "Actualizar Gato"
        }
    }

    private fun setupClickListeners() {
        btnSave.setOnClickListener {
            saveCat()
        }
    }

    private fun saveCat() {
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

        val cat = Cat(
            name = name,
            breed = breed,
            age = age,
            quantity = quantity,
            imageUrl = imageUrl,
            description = description
        )

        val databaseOperation = if (isEditing) {
            catsRef.child(catId!!).setValue(cat)
        } else {
            catsRef.push().setValue(cat)
        }

        databaseOperation.addOnCompleteListener { task ->
            showLoading(false)
            if (task.isSuccessful) {
                val message = if (isEditing) "Gato actualizado exitosamente" else "Gato agregado exitosamente"
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Error al guardar gato: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) ProgressBar.VISIBLE else ProgressBar.GONE
        btnSave.isEnabled = !show
    }
}