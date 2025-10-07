package com.example.users

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {

    private lateinit var editTextUsername: TextInputEditText
    private lateinit var editTextPassword: TextInputEditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Inicializar vistas
        editTextUsername = findViewById(R.id.editTextUsername)
        editTextPassword = findViewById(R.id.editTextPassword)

        // Configurar clic del botón de login
        findViewById<android.widget.Button>(R.id.buttonLogin).setOnClickListener {
            performLogin()
        }
    }

    private fun performLogin() {
        val username = editTextUsername.text.toString().trim()
        val password = editTextPassword.text.toString().trim()

        // Validar campos no vacíos
        if (username.isEmpty()) {
            editTextUsername.error = "Ingrese el usuario"
            editTextUsername.requestFocus()
            return
        }

        if (password.isEmpty()) {
            editTextPassword.error = "Ingrese la contraseña"
            editTextPassword.requestFocus()
            return
        }

        // Validar credenciales
        if (username == "admin" && password == "1234") {
            // Login exitoso
            Toast.makeText(this, "Login exitoso", Toast.LENGTH_SHORT).show()
            
            // Iniciar MainActivity
            val intent = Intent(this, MainActivity::class.java)
            // Evitar que el usuario pueda volver atrás al login
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } else {
            // Login fallido
            Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
            editTextPassword.setText("") // Limpiar contraseña
            editTextPassword.requestFocus()
        }
    }
}

