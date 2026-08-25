package com.example.devhoursapp

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.devhoursapp.databinding.ActivityTransactionDetailBinding
import java.text.SimpleDateFormat
import java.util.*

class TransactionDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTransactionDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTransactionDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // =========================
        // 📥 Get Data From Intent
        // =========================
        val userId = intent.getStringExtra("userId") ?: "-"
        val amount = intent.getDoubleExtra("amount", 0.0)
        val location = intent.getStringExtra("location") ?: "-"
        val deviceId = intent.getStringExtra("deviceId") ?: "-"
        val timestamp = intent.getLongExtra("timestamp", 0L)
        val riskScore = intent.getIntExtra("riskScore", 0)
        val status = intent.getStringExtra("status") ?: "-"
        val riskReason = intent.getStringExtra("riskReason") ?: "System Generated Decision"
        val processingTime = intent.getLongExtra("processingTimeMs", 0L)

        // =========================
        // 🕒 Format Timestamp
        // =========================
        val formattedTime = if (timestamp != 0L) {
            val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault())
            sdf.format(Date(timestamp))
        } else {
            "-"
        }

        // =========================
        // 📊 Bind Data To UI
        // =========================
        binding.detailUser.text = "User ID: $userId"
        binding.detailAmount.text = "Amount: ₹$amount"
        binding.detailLocation.text = "Location: $location"
        binding.detailDevice.text = "Device: $deviceId"
        binding.detailTime.text = "Time: $formattedTime"
        binding.detailRiskScore.text = "Risk Score: $riskScore"
        binding.detailStatus.text = "Status: $status"
        binding.detailReason.text = riskReason
        binding.detailProcessingTime.text = "Processing Time: ${processingTime} ms"

        // =========================
        // 🎨 Status Color Logic
        // =========================
        when (status) {
            "APPROVED" -> binding.detailStatus.setTextColor(Color.GREEN)
            "STEP-UP AUTH" -> binding.detailStatus.setTextColor(Color.parseColor("#FFA000"))
            "BLOCKED" -> binding.detailStatus.setTextColor(Color.RED)
            else -> binding.detailStatus.setTextColor(Color.WHITE)
        }

        // =========================
        // ⚡ 200ms Performance Check
        // =========================
        if (processingTime > 200) {
            binding.detailProcessingTime.setTextColor(Color.RED)
        } else {
            binding.detailProcessingTime.setTextColor(Color.GREEN)
        }

        // =========================
        // 👤 View User Profile
        // =========================
        binding.btnViewProfile.setOnClickListener {
            val intent = Intent(this, UserRiskProfileActivity::class.java)
            intent.putExtra("userId", userId)
            startActivity(intent)
        }
    }
}