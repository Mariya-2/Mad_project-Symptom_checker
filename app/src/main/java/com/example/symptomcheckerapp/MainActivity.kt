package com.example.symptomcheckerapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()

        // Splash screen delay
        Handler(Looper.getMainLooper()).postDelayed({
            checkUser()
        }, 2000) // 2 seconds delay
    }

    private fun checkUser() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            // User is signed in, redirect to Home
            startActivity(Intent(this, HomeActivity::class.java))
        } else {
            // User is signed out, redirect to Login
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish()
    }
}