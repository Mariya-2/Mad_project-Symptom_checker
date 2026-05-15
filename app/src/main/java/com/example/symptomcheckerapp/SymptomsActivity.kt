package com.example.symptomcheckerapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.Toast
import android.widget.ToggleButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.symptomcheckerapp.databinding.ActivitySymptomsBinding

class SymptomsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySymptomsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySymptomsBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnBack.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        val toggles = listOf(
            binding.tbFever, binding.tbCough, binding.tbHeadache, binding.tbFatigue, binding.tbVomiting
        )

        // Add haptic feedback to all toggle buttons
        toggles.forEach { tb ->
            tb.setOnClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            }
        }

        binding.btnAnalyze.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            
            val selectedSymptoms = mutableListOf<String>()

            if (binding.tbFever.isChecked) selectedSymptoms.add("Fever")
            if (binding.tbCough.isChecked) selectedSymptoms.add("Cough")
            if (binding.tbHeadache.isChecked) selectedSymptoms.add("Headache")
            if (binding.tbFatigue.isChecked) selectedSymptoms.add("Fatigue")
            if (binding.tbVomiting.isChecked) selectedSymptoms.add("Vomiting")

            if (selectedSymptoms.isEmpty()) {
                Toast.makeText(this, "Please select at least one symptom", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Show artificial "Analyzing" state for UI aesthetics
            binding.progressBar.visibility = View.VISIBLE
            binding.btnAnalyze.text = ""
            binding.btnAnalyze.isEnabled = false

            Handler(Looper.getMainLooper()).postDelayed({
                val hasFever = selectedSymptoms.contains("Fever")
                val hasCough = selectedSymptoms.contains("Cough")
                val hasHeadache = selectedSymptoms.contains("Headache")
                val hasVomiting = selectedSymptoms.contains("Vomiting")

                val result = when {
                    hasFever && hasCough -> "Flu"
                    hasFever && hasHeadache -> "Migraine"
                    hasFever && hasVomiting -> "Food Poisoning"
                    else -> "General Viral Infection"
                }

                binding.progressBar.visibility = View.GONE
                binding.btnAnalyze.text = "Analyze Symptoms"
                binding.btnAnalyze.isEnabled = true

                val intent = Intent(this, ResultActivity::class.java).apply {
                    putStringArrayListExtra("SYMPTOMS", ArrayList(selectedSymptoms))
                    putExtra("RESULT", result)
                }
                startActivity(intent)
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }, 1500) // 1.5 seconds delay for AI analysis effect
        }
    }
}