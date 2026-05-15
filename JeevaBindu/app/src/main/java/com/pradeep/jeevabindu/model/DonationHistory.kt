package com.pradeep.jeevabindu.model

data class DonationHistory(
    val id: String = "",
    val donorId: String = "",
    val hospitalName: String = "",
    val bloodGroup: String = "",
    val donatedOn: Long = System.currentTimeMillis(),
    val units: Int = 1
)
