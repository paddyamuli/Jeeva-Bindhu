package com.pradeep.jeevabindu.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object EligibilityUtils {
    private const val WAITING_DAYS = 90

    fun daysRemaining(lastDonationDate: Long): Int {
        if (lastDonationDate <= 0L) return 0
        val nextDate = lastDonationDate + TimeUnit.DAYS.toMillis(WAITING_DAYS.toLong())
        val remaining = nextDate - System.currentTimeMillis()
        return if (remaining <= 0L) 0 else TimeUnit.MILLISECONDS.toDays(remaining).toInt() + 1
    }

    fun isEligible(lastDonationDate: Long): Boolean = daysRemaining(lastDonationDate) == 0

    fun nextEligibleDate(lastDonationDate: Long): String {
        if (lastDonationDate <= 0L) return "Today"
        val nextDate = lastDonationDate + TimeUnit.DAYS.toMillis(WAITING_DAYS.toLong())
        return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(nextDate))
    }
}
