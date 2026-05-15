package com.pradeep.jeevabindu.utils

object ValidationUtils {
    fun isValidPhone(phone: String): Boolean = phone.filter(Char::isDigit).length == 10
    fun isValidAge(age: String): Boolean = age.toIntOrNull()?.let { it in 18..65 } == true
    fun sanitizedTopicPart(value: String): String = value.trim()
        .replace(Regex("[^A-Za-z0-9]+"), "_")
        .trim('_')
}
