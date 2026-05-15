package com.example.symptomcheckerapp

import android.content.Intent
import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.symptomcheckerapp.databinding.ActivityHomeBinding
import com.google.firebase.auth.FirebaseAuth
import java.util.*

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHomeBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()

        // ===============================
        // USER AUTH CHECK
        // ===============================
        val user = auth.currentUser
        if (user != null) {
            val emailPrefix =
                user.email?.substringBefore("@")?.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString()
                } ?: "User"

            binding.tvWelcome.text = "Hello, $emailPrefix 👋"
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // ===============================
        // START CHECK BUTTON
        // ===============================
        binding.cvCheckSymptoms.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            startActivity(Intent(this, SymptomsActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        // ===============================
        // HISTORY BUTTON
        // ===============================
        binding.cvHistory.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            startActivity(Intent(this, HistoryActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        // ===============================
        // LOGOUT BUTTON
        // ===============================
        binding.btnLogout.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finishAffinity()
        }

        // ===============================
        // AI CHAT ASSISTANT MODE
        // ===============================
        binding.btnAnalyze.setOnClickListener {

            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)

            val inputText = binding.etSymptoms.text.toString().trim().lowercase()

            if (inputText.isEmpty()) {
                binding.tvSuggestion.text = ""
                android.widget.Toast.makeText(this, "Please describe your symptoms first.", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Show Loading Animation
            binding.progressAi.visibility = android.view.View.VISIBLE
            binding.btnAnalyze.isEnabled = false
            binding.btnAnalyze.text = "Analyzing..."
            binding.tvSuggestion.text = ""

            // Simulate Network/AI Delay
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                val result = analyzeSymptoms(inputText)
                
                binding.progressAi.visibility = android.view.View.GONE
                binding.btnAnalyze.isEnabled = true
                binding.btnAnalyze.text = "Analyze Symptoms"
                
                binding.tvSuggestion.text = "Diagnosis: $result"
            }, 1500)
        }
    }

    // ===============================
    // KEYWORD ANALYSIS FUNCTION
    // ===============================
    private fun analyzeSymptoms(input: String): String {
        val hasFever = input.contains("fever")
        val hasCough = input.contains("cough")
        val hasHeadache = input.contains("headache")
        val hasVomiting = input.contains("vomiting")

        return when {
            hasFever && hasCough -> "Flu"
            hasHeadache && hasFever -> "Migraine"
            hasVomiting && hasFever -> "Food Poisoning"
            else -> "General Viral Infection"
        }
    }
}