package com.example.devhoursapp

import java.util.Calendar

class FraudEngine {

    fun evaluate(
        userId: String,
        amount: Double,
        location: String,
        deviceId: String,
        ipAddress: String,
        sessionId: String,
        networkType: String,
        merchantCategory: String,
        previousTransactions: List<TransactionModel>,
        userProfile: UserProfile?
    ): TransactionModel {

        val timestamp = System.currentTimeMillis()
        var riskScore = 0
        val reasons = mutableListOf<String>()

        // ================= PROFILE RULES =================

        userProfile?.let { profile ->

            if (profile.accountStatus != "ACTIVE") {
                return buildTransaction(
                    userId, amount, location, deviceId,
                    ipAddress, sessionId, networkType,
                    merchantCategory, timestamp,
                    100, "BLOCKED",
                    "ERR_ACCOUNT_INACTIVE",
                    false
                )
            }

            if (profile.kycStatus == "PENDING") {
                riskScore += 10
                reasons.add("ERR_KYC_PENDING")
            }

            if (amount > profile.dailyTransactionLimit) {
                return buildTransaction(
                    userId, amount, location, deviceId,
                    ipAddress, sessionId, networkType,
                    merchantCategory, timestamp,
                    95, "BLOCKED",
                    "ERR_DAILY_LIMIT",
                    false
                )
            }

            if (deviceId != profile.registeredDeviceId) {
                riskScore += 15
                reasons.add("ERR_NEW_DEVICE")
            }

            if (location != profile.registeredCity) {
                riskScore += 10
                reasons.add("ERR_NEW_CITY")
            }

            if (amount > profile.maxTransactionAmount) {
                riskScore += 20
                reasons.add("ERR_ABOVE_HISTORICAL_MAX")
            }

            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            if (hour !in profile.usualLoginStartHour..profile.usualLoginEndHour) {
                riskScore += 10
                reasons.add("ERR_UNUSUAL_TIME")
            }

            when (profile.riskCategory) {
                "HIGH" -> riskScore += 10
                "MEDIUM" -> riskScore += 5
            }
        }

        // ================= BEHAVIOR =================

        riskScore += calculateGeoRisk(userId, location, previousTransactions)
        riskScore += calculateVelocityRisk(userId, timestamp, previousTransactions)
        riskScore += calculateDeviceRisk(userId, deviceId, previousTransactions)
        riskScore += calculateAmountRisk(userId, amount, previousTransactions)
        riskScore += calculateIpRisk(ipAddress)
        riskScore += calculateNetworkRisk(networkType)

        // ================= COORDINATED ATTACK =================

        val coordinated = detectCoordinatedAttack(
            amount,
            merchantCategory,
            timestamp,
            previousTransactions
        )

        if (coordinated) {
            riskScore = (riskScore * 1.25).toInt()
            reasons.add("ERR_COORDINATED_ATTACK")
        }

        if (riskScore > 100) riskScore = 100

        var status = when {
            riskScore >= 80 -> "BLOCKED"
            riskScore >= 40 -> "STEP-UP AUTH"
            else -> "APPROVED"
        }

        // ================= PROGRESSIVE ESCALATION =================

        val escalation = checkProgressiveEscalation(
            userId,
            riskScore,
            previousTransactions,
            timestamp
        )

        if (escalation) {
            status = "BLOCKED"
            reasons.add("ERR_PROGRESSIVE_ESCALATION")
        }

        return buildTransaction(
            userId,
            amount,
            location,
            deviceId,
            ipAddress,
            sessionId,
            networkType,
            merchantCategory,
            timestamp,
            riskScore,
            status,
            reasons.joinToString(", "),
            coordinated
        )
    }

    private fun checkProgressiveEscalation(
        userId: String,
        currentRisk: Int,
        previous: List<TransactionModel>,
        timestamp: Long
    ): Boolean {

        val window = 15 * 60 * 1000

        val stepUps = previous.filter {
            it.userId == userId &&
                    it.status == "STEP-UP AUTH" &&
                    timestamp - it.timestamp <= window
        }

        return stepUps.size >= 3 && currentRisk >= 60
    }

    private fun detectCoordinatedAttack(
        amount: Double,
        merchantCategory: String,
        timestamp: Long,
        previous: List<TransactionModel>
    ): Boolean {

        val window = 2 * 60 * 1000
        val lower = amount * 0.95
        val upper = amount * 1.05

        val similar = previous.filter {
            it.timestamp >= timestamp - window &&
                    it.amount in lower..upper &&
                    it.merchantCategory == merchantCategory
        }

        return similar.map { it.userId }.toSet().size >= 5
    }

    private fun calculateGeoRisk(userId: String, location: String, previous: List<TransactionModel>): Int {
        val last = previous.lastOrNull { it.userId == userId }
        return if (last != null && last.location != location) 10 else 0
    }

    private fun calculateVelocityRisk(userId: String, time: Long, previous: List<TransactionModel>): Int {
        val recent = previous.filter {
            it.userId == userId && time - it.timestamp < 60_000
        }
        return if (recent.size >= 4) 20 else 0
    }

    private fun calculateDeviceRisk(userId: String, deviceId: String, previous: List<TransactionModel>): Int {
        val last = previous.lastOrNull { it.userId == userId }
        return if (last != null && last.deviceId != deviceId) 10 else 0
    }

    private fun calculateAmountRisk(userId: String, amount: Double, previous: List<TransactionModel>): Int {
        val userTx = previous.filter { it.userId == userId }
        if (userTx.isEmpty()) return 0
        val avg = userTx.map { it.amount }.average()
        return if (amount > avg * 4) 20 else 0
    }

    private fun calculateIpRisk(ip: String) =
        if (ip.startsWith("203.")) 15 else 0

    private fun calculateNetworkRisk(type: String) =
        when (type) {
            "PUBLIC_WIFI" -> 15
            "VPN" -> 10
            else -> 0
        }

    private fun buildTransaction(
        userId: String,
        amount: Double,
        location: String,
        deviceId: String,
        ipAddress: String,
        sessionId: String,
        networkType: String,
        merchantCategory: String,
        timestamp: Long,
        riskScore: Int,
        status: String,
        reason: String,
        coordinated: Boolean
    ) = TransactionModel(
        userId = userId,
        amount = amount,
        location = location,
        deviceId = deviceId,
        timestamp = timestamp,
        ipAddress = ipAddress,
        sessionId = sessionId,
        networkType = networkType,
        merchantCategory = merchantCategory,
        riskScore = riskScore,
        status = status,
        riskReason = reason,
        coordinatedAttack = coordinated
    )
}