package com.pradeep.jeevabindu.model

data class DonorResponse(
    val donorId: String = "",
    val donorName: String = "",
    val phoneNumber: String = "",
    val bloodGroup: String = "",
    val town: String = "",
    val responding: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)
