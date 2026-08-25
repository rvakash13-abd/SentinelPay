package com.example.devhoursapp

import android.Manifest
import android.animation.ValueAnimator
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.devhoursapp.databinding.ActivityMainBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TransactionAdapter
    private lateinit var viewModel: TransactionViewModel

    private val fraudEngine = FraudEngine()

    private var currentFilter = "ALL"
    private var fullList = emptyList<TransactionModel>()
    private var monitoringJob: Job? = null

    private val channelId = "sentinelpay_channel"

    private var lastTotal = 0
    private var lastApproved = 0
    private var lastStepUp = 0
    private var lastBlocked = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        createNotificationChannel()
        requestNotificationPermission()

        setupViewModel()
        setupRecyclerView()
        observeTransactions()
        setupFilters()
        setupMonitoring()
        setupFab()
    }

    private fun setupViewModel() {
        val db = AppDatabase.getDatabase(this)
        val repo = TransactionRepository(db.transactionDao())
        val factory = TransactionViewModelFactory(repo)
        viewModel = ViewModelProvider(this, factory)[TransactionViewModel::class.java]
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter(emptyList())
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun observeTransactions() {
        lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.allTransactions.collect { list ->
                    fullList = list
                    updateDashboardCounts(list)
                    applyFilter()
                }
            }
        }
    }

    // =========================
    // Dashboard Counters
    // =========================

    private fun animateCounter(view: TextView, label: String, from: Int, to: Int) {
        if (from == to) {
            view.text = "$label: $to"
            return
        }

        val animator = ValueAnimator.ofInt(from, to)
        animator.duration = 400
        animator.addUpdateListener {
            view.text = "$label: ${it.animatedValue as Int}"
        }
        animator.start()
    }

    private fun updateDashboardCounts(list: List<TransactionModel>) {

        val total = list.size
        val approved = list.count { it.status == "APPROVED" }
        val stepUp = list.count { it.status == "STEP-UP AUTH" }
        val blocked = list.count { it.status == "BLOCKED" }

        animateCounter(binding.totalCount, "Total", lastTotal, total)
        animateCounter(binding.approvedCount, "Approved", lastApproved, approved)
        animateCounter(binding.stepUpCount, "Step-Up", lastStepUp, stepUp)
        animateCounter(binding.blockedCount, "Blocked", lastBlocked, blocked)

        lastTotal = total
        lastApproved = approved
        lastStepUp = stepUp
        lastBlocked = blocked
    }

    // =========================
    // Filters
    // =========================

    private fun applyFilter() {
        val filtered = when (currentFilter) {
            "APPROVED" -> fullList.filter { it.status == "APPROVED" }
            "STEP-UP AUTH" -> fullList.filter { it.status == "STEP-UP AUTH" }
            "BLOCKED" -> fullList.filter { it.status == "BLOCKED" }
            else -> fullList
        }
        adapter.updateList(filtered)
    }

    private fun setupFilters() {
        binding.filterAll.setOnClickListener { currentFilter = "ALL"; applyFilter() }
        binding.filterApproved.setOnClickListener { currentFilter = "APPROVED"; applyFilter() }
        binding.filterStepUp.setOnClickListener { currentFilter = "STEP-UP AUTH"; applyFilter() }
        binding.filterBlocked.setOnClickListener { currentFilter = "BLOCKED"; applyFilter() }
    }

    // =========================
    // Monitoring
    // =========================

    private fun setupMonitoring() {
        binding.btnMonitor.setOnClickListener {
            if (monitoringJob == null) {
                binding.btnMonitor.text = "Stop Monitoring"
                monitoringJob = lifecycleScope.launch {
                    while (true) {
                        delay(2500)
                        simulateTransaction()
                    }
                }
            } else {
                binding.btnMonitor.text = "Start Monitoring"
                monitoringJob?.cancel()
                monitoringJob = null
            }
        }
    }

    private fun setupFab() {
        binding.fabAdd.setOnClickListener { simulateTransaction() }
    }

    // =========================
    // 🔥 Simulation Engine (5 USERS)
    // =========================

    private fun simulateTransaction() {

        val userId = "USER${(1..5).random()}"   // ✅ FIXED
        val amount = listOf(500.0, 1500.0, 3000.0, 8000.0, 15000.0, 25000.0).random()
        val location = listOf("Chennai", "Delhi", "Mumbai", "Bangalore", "Hyderabad").random()
        val deviceId = listOf("DeviceA", "DeviceB").random()
        val ipAddress = listOf("192.168.1.10", "203.0.113.5").random()
        val sessionId = "SESSION${(1..5).random()}"
        val networkType = listOf("MOBILE", "WIFI", "PUBLIC_WIFI", "VPN").random()
        val merchantCategory = listOf("GROCERY", "FUEL", "E-COMMERCE", "UPI_TRANSFER").random()

        val userProfile = UserProfileRepository.getProfile(userId)

        val tx = fraudEngine.evaluate(
            userId,
            amount,
            location,
            deviceId,
            ipAddress,
            sessionId,
            networkType,
            merchantCategory,
            fullList,
            userProfile
        )

        lifecycleScope.launch {

            val insertedId = viewModel.insertAndReturnId(tx)

            if (tx.status == "STEP-UP AUTH") {
                val intent = Intent(this@MainActivity, OtpActivity::class.java)
                intent.putExtra("transactionId", insertedId)
                startActivity(intent)
            }

            if (tx.status == "BLOCKED") {
                showFraudAlert(tx)
            }

            if (tx.coordinatedAttack) {
                showCoordinatedAttackAlert()
            }

            showNotification(tx)
        }
    }

    // =========================
    // Alerts
    // =========================

    private fun showFraudAlert(tx: TransactionModel) {
        AlertDialog.Builder(this)
            .setTitle("🚨 FRAUD DETECTED")
            .setMessage(
                "User: ${tx.userId}\n" +
                        "Amount: ₹${tx.amount}\n" +
                        "Risk Score: ${tx.riskScore}\n\n" +
                        "Reason:\n${tx.riskReason}"
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showCoordinatedAttackAlert() {
        AlertDialog.Builder(this)
            .setTitle("🚨 COORDINATED ATTACK")
            .setMessage(
                "5+ users executed similar transactions\n" +
                        "within 2 minutes.\n\n" +
                        "Group risk multiplier applied."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    // =========================
    // Notifications
    // =========================

    private fun showNotification(tx: TransactionModel) {

        val message = when (tx.status) {
            "APPROVED" -> "₹${tx.amount} debited successfully"
            "STEP-UP AUTH" -> "Authentication required"
            "BLOCKED" -> "Transaction blocked"
            else -> "Transaction processed"
        }

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("SentinelPay")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(this)
                .notify(System.currentTimeMillis().toInt(), builder.build())
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "SentinelPay Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1
                )
            }
        }
    }
}