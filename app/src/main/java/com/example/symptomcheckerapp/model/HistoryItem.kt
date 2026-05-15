package com.example.symptomcheckerapp.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class HistoryItem(
    @DocumentId
    val id: String = "",
    val userId: String = "",
    val symptoms: List<String> = emptyList(),
    val result: String = "",
    val riskPercentage: Int = 0,
    @ServerTimestamp
    val timestamp: Date? = null
)
