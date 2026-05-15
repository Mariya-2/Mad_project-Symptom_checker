package com.example.symptomcheckerapp

import android.os.Bundle
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.symptomcheckerapp.adapter.HistoryAdapter
import com.example.symptomcheckerapp.databinding.ActivityHistoryBinding
import com.example.symptomcheckerapp.model.HistoryItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
        binding.toolbar.setNavigationOnClickListener {
            it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            finish()
        }

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        adapter = HistoryAdapter()
        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = adapter

        fetchHistory()
    }

    private fun fetchHistory() {
        val user = auth.currentUser

        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.rvHistory.visibility = View.GONE
        binding.llEmptyState.visibility = View.GONE

        // Re-added .orderBy to enforce order and use index.
        firestore.collection("symptoms_history")
            .whereEqualTo("userId", user.uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener(this) { snapshots, e ->
                if (e != null) {
                    binding.progressBar.visibility = View.GONE
                    Log.e("HistoryActivity", "Firestore error: ", e)
                    
                    if (e.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.FAILED_PRECONDITION) {
                        Toast.makeText(this, "Index required! Check Logcat for the link to create a Composite Index.", Toast.LENGTH_LONG).show()
                        Log.e("HistoryActivity", "To fix FAILED_PRECONDITION, click the link in the error message to create the required composite index.")
                    } else {
                        Toast.makeText(this, "Error loading history. Check logs.", Toast.LENGTH_LONG).show()
                    }
                    return@addSnapshotListener
                }

                binding.progressBar.visibility = View.GONE

                if (snapshots == null || snapshots.isEmpty) {
                    adapter.submitList(emptyList())
                    binding.llEmptyState.visibility = View.VISIBLE
                    binding.rvHistory.visibility = View.GONE
                    return@addSnapshotListener
                }

                val historyList = mutableListOf<HistoryItem>()
                for (doc in snapshots.documents) {
                    try {
                        val item = doc.toObject(HistoryItem::class.java)
                        if (item != null) {
                            historyList.add(item)
                        }
                    } catch (ex: Exception) {
                        Log.e("HistoryActivity", "Error parsing document ${doc.id}", ex)
                    }
                }

                // Submit list to the adapter
                adapter.submitList(historyList)
                // Fix: RecyclerView sometimes doesn't refresh layout with ListAdapter immediately if it is empty before
                adapter.notifyDataSetChanged()

                if (historyList.isEmpty()) {
                    binding.llEmptyState.visibility = View.VISIBLE
                    binding.rvHistory.visibility = View.GONE
                } else {
                    binding.llEmptyState.visibility = View.GONE
                    binding.rvHistory.visibility = View.VISIBLE
                }
            }
    }
}