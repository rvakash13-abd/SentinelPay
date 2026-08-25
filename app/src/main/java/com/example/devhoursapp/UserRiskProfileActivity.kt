package com.example.devhoursapp

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import com.example.devhoursapp.databinding.ActivityUserRiskProfileBinding
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.components.XAxis
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class UserRiskProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserRiskProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityUserRiskProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val userId = intent.getStringExtra("userId") ?: return
        binding.profileUserId.text = "User: $userId"

        val dao = AppDatabase.getDatabase(this).transactionDao()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                dao.getTransactionsByUser(userId).collect { transactions ->

                    if (transactions.isEmpty()) {
                        binding.profileTotal.text = "No transactions found"
                        binding.profileRiskLevel.text = ""
                        binding.riskChart.clear()
                        return@collect
                    }

                    // =========================
                    // 📊 Metrics
                    // =========================
                    val total = transactions.size
                    val approved = transactions.count { it.status == "APPROVED" }
                    val stepUp = transactions.count { it.status == "STEP-UP AUTH" }
                    val blocked = transactions.count { it.status == "BLOCKED" }

                    val avgRisk = transactions.map { it.riskScore }.average()
                    val maxRisk = transactions.maxOf { it.riskScore }

                    val uniqueDevices = transactions.map { it.deviceId }.toSet().size
                    val uniqueLocations = transactions.map { it.location }.toSet().size

                    binding.profileTotal.text = "Total Transactions: $total"
                    binding.profileApproved.text = "Approved: $approved"
                    binding.profileStepUp.text = "Step-Up Auth: $stepUp"
                    binding.profileBlocked.text = "Blocked: $blocked"
                    binding.profileAvgRisk.text = "Average Risk: ${avgRisk.roundToInt()}"
                    binding.profileMaxRisk.text = "Highest Risk: $maxRisk"
                    binding.profileDevices.text = "Devices Used: $uniqueDevices"
                    binding.profileLocations.text = "Locations Used: $uniqueLocations"

                    // =========================
                    // 🚦 Risk Classification
                    // =========================
                    val riskLevel = when {
                        blocked >= 2 || avgRisk >= 60 -> "HIGH RISK USER"
                        avgRisk >= 30 -> "MEDIUM RISK USER"
                        else -> "LOW RISK USER"
                    }

                    binding.profileRiskLevel.text = riskLevel

                    when (riskLevel) {
                        "HIGH RISK USER" ->
                            binding.profileRiskLevel.setTextColor(Color.RED)

                        "MEDIUM RISK USER" ->
                            binding.profileRiskLevel.setTextColor(Color.parseColor("#FFA000"))

                        else ->
                            binding.profileRiskLevel.setTextColor(Color.GREEN)
                    }

                    // =========================
                    // 📈 Animated Risk Chart
                    // =========================
                    setupRiskChart(transactions)
                }
            }
        }
    }

    private fun setupRiskChart(transactions: List<TransactionModel>) {

        val entries = ArrayList<Entry>()

        transactions
            .sortedBy { it.timestamp }
            .forEachIndexed { index, transaction ->
                entries.add(
                    Entry(index.toFloat(), transaction.riskScore.toFloat())
                )
            }

        val dataSet = LineDataSet(entries, "Risk Trend").apply {
            color = Color.CYAN
            setCircleColor(Color.YELLOW)
            valueTextColor = Color.WHITE
            lineWidth = 2f
            circleRadius = 4f
            setDrawFilled(true)
            fillColor = Color.CYAN
        }

        val lineData = LineData(dataSet)

        binding.riskChart.apply {
            data = lineData
            description.isEnabled = false
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.textColor = Color.WHITE
            axisLeft.textColor = Color.WHITE
            axisRight.isEnabled = false
            legend.textColor = Color.WHITE
            setTouchEnabled(false)
            animateY(1000)
            invalidate()
        }
    }
}