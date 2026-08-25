package com.example.devhoursapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionModel(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val userId: String,
    val amount: Double,
    val location: String,
    val deviceId: String,
    val timestamp: Long = System.currentTimeMillis(),

    val ipAddress: String,
    val sessionId: String,
    val networkType: String,

    val merchantCategory: String,   // 🔥 REQUIRED

    val riskScore: Int,
    val status: String,
    val riskReason: String,

    val coordinatedAttack: Boolean = false   // 🔥 NEW FLAG
)