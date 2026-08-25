package com.example.devhoursapp

object UserProfileRepository {

    private val profiles = listOf(

        UserProfile(
            userId = "USER1",
            registeredCity = "Chennai",
            registeredDeviceId = "DeviceA",
            avgTransactionAmount = 2000.0,
            maxTransactionAmount = 15000.0,
            dailyTransactionLimit = 30000.0,
            usualLoginStartHour = 8,
            usualLoginEndHour = 22,
            riskCategory = "LOW",
            kycStatus = "VERIFIED",
            accountStatus = "ACTIVE"
        ),

        UserProfile(
            userId = "USER2",
            registeredCity = "Delhi",
            registeredDeviceId = "DeviceB",
            avgTransactionAmount = 5000.0,
            maxTransactionAmount = 20000.0,
            dailyTransactionLimit = 40000.0,
            usualLoginStartHour = 9,
            usualLoginEndHour = 21,
            riskCategory = "MEDIUM",
            kycStatus = "VERIFIED",
            accountStatus = "ACTIVE"
        ),

        UserProfile(
            userId = "USER3",
            registeredCity = "Mumbai",
            registeredDeviceId = "DeviceA",
            avgTransactionAmount = 8000.0,
            maxTransactionAmount = 30000.0,
            dailyTransactionLimit = 50000.0,
            usualLoginStartHour = 10,
            usualLoginEndHour = 20,
            riskCategory = "HIGH",
            kycStatus = "PENDING",
            accountStatus = "ACTIVE"
        ),

        UserProfile(
            userId = "USER4",
            registeredCity = "Bangalore",
            registeredDeviceId = "DeviceB",
            avgTransactionAmount = 3500.0,
            maxTransactionAmount = 18000.0,
            dailyTransactionLimit = 35000.0,
            usualLoginStartHour = 7,
            usualLoginEndHour = 23,
            riskCategory = "LOW",
            kycStatus = "VERIFIED",
            accountStatus = "ACTIVE"
        ),

        UserProfile(
            userId = "USER5",
            registeredCity = "Hyderabad",
            registeredDeviceId = "DeviceA",
            avgTransactionAmount = 6000.0,
            maxTransactionAmount = 25000.0,
            dailyTransactionLimit = 45000.0,
            usualLoginStartHour = 8,
            usualLoginEndHour = 22,
            riskCategory = "MEDIUM",
            kycStatus = "VERIFIED",
            accountStatus = "ACTIVE"
        )
    )

    fun getProfile(userId: String): UserProfile? {
        return profiles.find { it.userId == userId }
    }
}