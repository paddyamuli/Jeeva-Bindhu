package com.pradeep.jeevabindu.model

data class AppUser(
    val id: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val bloodGroup: String = "",
    val age: Int = 0,
    val gender: String = "",
    val state: String = "",
    val district: String = "",
    val taluka: String = "",
    val town: String = "",
    val lastDonationDate: Long = 0L,
    val available: Boolean = true,
    val role: String = UserRole.DONOR.name,
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
