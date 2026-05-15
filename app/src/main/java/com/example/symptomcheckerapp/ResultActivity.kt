package com.example.symptomcheckerapp

import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.animation.DecelerateInterpolator
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.symptomcheckerapp.databinding.ActivityResultBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Setup View Binding and UI
        binding = ActivityResultBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // 2. Receive Data from Intent
        val symptoms = intent.getStringArrayListExtra("SYMPTOMS") ?: arrayListOf()
        val result = intent.getStringExtra("RESULT") ?: "Unknown"

        // 3. Calculate Risk and get Recommendation
        val riskPercentage = calculateRisk(symptoms.size)
        val doctorRec = getDoctorRecommendation(result, riskPercentage)

        // 4. Determine UI Colors based on Risk
        val riskLevel: String
        val riskColor: Int
        when (riskPercentage) {
            in 0..30 -> {
                riskLevel = "Low"
                riskColor = Color.parseColor("#00E676") // Green
            }
            in 31..60 -> {
                riskLevel = "Medium"
                riskColor = Color.parseColor("#FFA726") // Orange
            }
            else -> {
                riskLevel = "High"
                riskColor = Color.parseColor("#FF5252") // Red
            }
        }

        // 5. Update UI Components
        binding.tvPredictedCondition.text = result
        binding.tvRiskLevel.text = "Risk Level: $riskLevel"
        binding.tvRiskLevel.setTextColor(riskColor)
        binding.tvRiskPercent.setTextColor(riskColor)

        // Update Doctor Section Text (Assuming index 1 is your text label)
        if (binding.doctorContainer.childCount >= 2) {
            val doctorLabel = binding.doctorContainer.getChildAt(1) as TextView
            doctorLabel.text = "Recommended: ${doctorRec.title}"
        }

        // Apply color to progress bar
        val wrappedDrawable = DrawableCompat.wrap(binding.progressRisk.progressDrawable)
        DrawableCompat.setTint(wrappedDrawable, riskColor)
        binding.progressRisk.progressDrawable = wrappedDrawable

        // Start Meter Animation
        animateRiskMeter(riskPercentage)

        // 6. Handle High Risk Warnings
        if (riskPercentage >= 80) {
            binding.tvRiskLevel.text = doctorRec.specialNote ?: "Consult a doctor immediately."
            binding.root.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }

        // 7. Click Listeners
        // Fix: Make sure both container and icon click are captured if needed,
        // though making the container clickable is usually enough.
        binding.doctorContainer.setOnClickListener {
            navigateToDoctorRecommendation(result, riskPercentage)
        }

        // Optional: also attach listener to the inner frame layout/icon directly just in case
        val doctorIconFrame = binding.doctorContainer.getChildAt(0)
        doctorIconFrame?.setOnClickListener {
            navigateToDoctorRecommendation(result, riskPercentage)
        }

        binding.btnBackHome.setOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            val homeIntent = Intent(this, HomeActivity::class.java)
            homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(homeIntent)
            finish()
        }

        // 8. Save Data to Firestore
        saveHistoryToFirestore(result, riskPercentage, riskLevel, doctorRec.title, symptoms)
    }

    // --- Helper Logic Functions ---

    private fun navigateToDoctorRecommendation(result: String, riskPercentage: Int) {
        try {
            // Fix: Add Toast debugging message and smooth transition animation
            android.widget.Toast.makeText(this, "Loading recommendations...", android.widget.Toast.LENGTH_SHORT).show()

            val intent = Intent(this, DoctorActivity::class.java).apply {
                putExtra("RESULT", result)
                putExtra("RISK", riskPercentage)
            }
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        } catch (e: Exception) {
            android.widget.Toast.makeText(this, "Error opening recommendation: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
            Log.e("ResultActivity", "Error navigating to DoctorActivity", e)
        }
    }

    private fun calculateRisk(symptomCount: Int): Int {
        return when (symptomCount) {
            0, 1 -> 20
            2 -> 50
            else -> 80
        }
    }

    private fun animateRiskMeter(target: Int) {
        val animator = ValueAnimator.ofInt(0, target)
        animator.duration = 1200
        animator.interpolator = DecelerateInterpolator()
        animator.addUpdateListener { animation ->
            val value = animation.animatedValue as Int
            binding.progressRisk.progress = value
            binding.tvRiskPercent.text = "$value%"
        }
        animator.start()
    }

    data class DoctorInfo(val title: String, val explanation: String, val specialNote: String? = null)

    private fun getDoctorRecommendation(condition: String, riskScore: Int): DoctorInfo {
        val info = when (condition.lowercase().trim()) {
            "flu", "general viral infection" ->
                DoctorInfo("General Physician", "Treats common illnesses.")
            "migraine" ->
                DoctorInfo("Neurologist", "Specializes in brain/nerve disorders.")
            "food poisoning" ->
                DoctorInfo("Gastroenterologist", "Specializes in the digestive system.")
            else ->
                DoctorInfo("General Physician", "Consult for an initial check-up.")
        }
        return if (riskScore >= 80) info.copy(specialNote = "URGENT: Consult a doctor immediately.") else info
    }

    private fun saveHistoryToFirestore(
        condition: String,
        riskScore: Int,
        riskLevel: String,
        doctorType: String,
        symptoms: List<String>
    ) {
        val userId = auth.currentUser?.uid ?: "Anonymous"
        val historyItem = hashMapOf(
            "userId" to userId,
            "symptoms" to symptoms,
            "result" to condition,
            "riskPercentage" to riskScore,
            "riskLevel" to riskLevel,
            "recommendedDoctor" to doctorType,
            "timestamp" to FieldValue.serverTimestamp()
        )

        firestore.collection("symptoms_history")
            .add(historyItem)
            .addOnFailureListener { e -> Log.e("Firestore", "Error saving", e) }
    }
}