package com.pradeep.jeevabindu.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DONOR = "donor"
    const val ADMIN = "admin"
    const val EMERGENCY_DETAILS = "emergency/{alertId}"
    const val PROFILE = "profile"
    const val TRACKER = "tracker"
    const val NOTIFICATIONS = "notifications"

    fun emergency(alertId: String) = "emergency/$alertId"
}
