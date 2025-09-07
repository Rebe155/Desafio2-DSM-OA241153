package com.example.desafio2.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.desafio2.R
import com.google.firebase.auth.FirebaseAuth

class RegisterActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirm = findViewById<EditText>(R.id.etConfirmPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val progress = findViewById<ProgressBar>(R.id.progressRegister)

        btnRegister.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString()
            val conf = etConfirm.text.toString()

            if (email.isEmpty()) {
                etEmail.error = "Ingrese correo"
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Formato de correo inválido"
                return@setOnClickListener
            }
            if (pass.length < 6) {
                etPassword.error = "Mínimo 6 caracteres"
                return@setOnClickListener
            }
            if (pass != conf) {
                etConfirm.error = "Las contraseñas no coinciden"
                return@setOnClickListener
            }

            progress.visibility = android.view.View.VISIBLE
            auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener {
                    progress.visibility = android.view.View.GONE
                    Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
                .addOnFailureListener { ex ->
                    progress.visibility = android.view.View.GONE
                    Toast.makeText(this, "Error: ${ex.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}
