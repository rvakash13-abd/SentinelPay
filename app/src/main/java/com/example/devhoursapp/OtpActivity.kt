package com.example.devhoursapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.devhoursapp.databinding.ActivityOtpBinding
import kotlinx.coroutines.launch

class OtpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtpBinding
    private lateinit var viewModel: TransactionViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = AppDatabase.getDatabase(this)
        val repository = TransactionRepository(database.transactionDao())
        val factory = TransactionViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[TransactionViewModel::class.java]

        val transactionId = intent.getLongExtra("transactionId", -1L)

        binding.btnSubmitOtp.setOnClickListener {

            val enteredOtp = binding.etOtp.text.toString().trim()

            if (transactionId == -1L) {
                Toast.makeText(this, "Invalid Transaction", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {

                if (enteredOtp == "1234") {
                    viewModel.updateStatus(transactionId, "APPROVED")
                    Toast.makeText(
                        this@OtpActivity,
                        "Transaction Approved",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    viewModel.updateStatus(transactionId, "BLOCKED")
                    Toast.makeText(
                        this@OtpActivity,
                        "Invalid OTP. Transaction Blocked",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                finish()
            }
        }
    }
}