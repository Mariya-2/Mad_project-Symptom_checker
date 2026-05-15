package com.example.symptomcheckerapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.symptomcheckerapp.databinding.ActivityDoctorBinding

// ✅ Data Class (MUST be outside the Activity class)

class DoctorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDoctorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDoctorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val result = intent.getStringExtra("RESULT") ?: "Unknown"
        val risk = intent.getIntExtra("RISK", 0)

        val recommendation = getDoctorRecommendation(result, risk)

        // ✅ Set doctor details
        binding.tvDoctorType.text = recommendation.doctorType
        binding.tvDoctorDescription.text = recommendation.description

        // ✅ Show risk badge text
        binding.tvRiskLevel.text = "Risk: $risk%"

        // Optional: Change badge color based on risk
        when {
            risk >= 80 -> binding.tvRiskLevel.setTextColor(getColor(R.color.risk_high))
            risk >= 50 -> binding.tvRiskLevel.setTextColor(getColor(R.color.risk_medium))
            else -> binding.tvRiskLevel.setTextColor(getColor(R.color.risk_low))
        }
    }

    private fun getDoctorRecommendation(
        result: String,
        riskPercentage: Int
    ): DoctorRecommendation {

        val doctor = when (result) {

            "Flu" -> DoctorRecommendation(
                "General Physician",
                "Treats common infections like flu and fever."
            )

            "Migraine" -> DoctorRecommendation(
                "Neurologist",
                "Specialist in brain and nerve-related conditions like migraines."
            )

            "Food Poisoning" -> DoctorRecommendation(
                "Gastroenterologist",
                "Treats stomach and digestive system disorders."
            )

            "Heart Pain" -> DoctorRecommendation(
                "Cardiologist",
                "Specialist in heart and blood-related conditions."
            )

            "Skin Allergy" -> DoctorRecommendation(
                "Dermatologist",
                "Treats skin-related conditions and allergies."
            )

            else -> DoctorRecommendation(
                "General Physician",
                "Can diagnose and treat general health issues."
            )
        }

        // ✅ Add emergency note if risk is high
        return if (riskPercentage >= 80) {
            doctor.copy(
                description = doctor.description +
                        "\n\n⚠️ High risk detected. Please consult immediately."
            )
        } else {
            doctor
        }
    }
}