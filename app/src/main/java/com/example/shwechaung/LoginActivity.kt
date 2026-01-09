package com.example.shwechaung

import android.content.Context // Import Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.shwechaung.data.dbHelper
import com.example.shwechaung.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var db: dbHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = dbHelper(this)

        db.checkAndCreateDefaultUser()

        val prefs = getSharedPreferences("LatexAppPrefs", Context.MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean("IS_LOGGED_IN", false)

        if (isLoggedIn) {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        binding.btnLogin.setOnClickListener {
            handleLogin()
        }
    }

    private fun handleLogin() {
        val username = binding.etLoginUser.text.toString().trim()
        val password = binding.etLoginPass.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val isValid = db.authenticateUser(username, password)

        if (isValid) {
            val role = db.getUserRole(username)

            val prefs = getSharedPreferences("LatexAppPrefs", Context.MODE_PRIVATE)
            val editor = prefs.edit()
            editor.putString("USER_ROLE", role) // Important: Save the role!
            editor.putBoolean("IS_LOGGED_IN", true)
            editor.apply()

            Toast.makeText(this, "Login Successful: $role", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Invalid Username or Password", Toast.LENGTH_SHORT).show()
        }
    }
}