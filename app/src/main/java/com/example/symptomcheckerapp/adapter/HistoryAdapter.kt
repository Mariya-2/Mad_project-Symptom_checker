package com.example.symptomcheckerapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.symptomcheckerapp.R
import com.example.symptomcheckerapp.databinding.ItemHistoryBinding
import com.example.symptomcheckerapp.model.HistoryItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter : ListAdapter<HistoryItem, HistoryAdapter.HistoryViewHolder>(HistoryDiffCallback()) {

    class HistoryViewHolder(val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.tvResult.text = item.result
        holder.binding.tvSymptoms.text = "Symptoms: ${item.symptoms.joinToString(", ")}"

        // Handle Risk Badge
        val context = holder.binding.root.context
        val (riskText, riskColorId) = when {
            item.riskPercentage >= 80 -> "High Risk" to R.color.risk_high
            item.riskPercentage >= 50 -> "Medium Risk" to R.color.risk_medium
            item.riskPercentage > 0 -> "Low Risk" to R.color.risk_low
            else -> "Unknown Risk" to R.color.text_white_secondary
        }

        if (item.riskPercentage > 0) {
            holder.binding.tvRiskBadge.visibility = View.VISIBLE
            holder.binding.tvRiskBadge.text = "$riskText (${item.riskPercentage}%)"
            holder.binding.tvRiskBadge.setTextColor(ContextCompat.getColor(context, riskColorId))
        } else {
            holder.binding.tvRiskBadge.visibility = View.GONE
        }

        val date = item.timestamp
        if (date != null) {
            val format = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            holder.binding.tvDate.text = format.format(date)
        } else {
            holder.binding.tvDate.text = "Unknown Date"
        }
    }

    class HistoryDiffCallback : DiffUtil.ItemCallback<HistoryItem>() {
        override fun areItemsTheSame(oldItem: HistoryItem, newItem: HistoryItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: HistoryItem, newItem: HistoryItem): Boolean {
            return oldItem == newItem
        }
    }
}