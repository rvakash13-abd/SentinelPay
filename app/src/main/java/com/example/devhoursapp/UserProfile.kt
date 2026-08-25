package com.example.devhoursapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(

    @PrimaryKey
    val userId: String,

    val registeredCity: String,
    val registeredDeviceId: String,

    val avgTransactionAmount: Double,
    val maxTransactionAmount: Double,
    val dailyTransactionLimit: Double,

    val usualLoginStartHour: Int,
    val usualLoginEndHour: Int,

    val riskCategory: String,   // LOW / MEDIUM / HIGH
    val kycStatus: String,      // VERIFIED / PENDING
    val accountStatus: String   // ACTIVE / SUSPENDED
)