package com.pradeep.jeevabindu.model

data class AppNotification(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val emergencyId: String = "",
    val read: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
