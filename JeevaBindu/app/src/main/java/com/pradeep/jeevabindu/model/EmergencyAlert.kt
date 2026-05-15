package com.pradeep.jeevabindu.model

data class EmergencyAlert(
    val id: String = "",
    val bloodGroupRequired: String = "",
    val unitsRequired: Int = 1,
    val hospitalName: String = "",
    val contactNumber: String = "",
    val taluka: String = "",
    val town: String = "",
    val description: String = "",
    val createdBy: String = "",
    val active: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)
